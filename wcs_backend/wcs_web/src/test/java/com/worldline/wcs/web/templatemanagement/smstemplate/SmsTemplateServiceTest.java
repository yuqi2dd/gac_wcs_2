package com.worldline.wcs.web.templatemanagement.smstemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.dataselector.DataSelectorRow;
import com.worldline.wcs.base.jpa.dataselector.DataSelectorRowRepository;
import com.worldline.wcs.base.jpa.legacycc.TmpTaskTypeAuthRepository;
import com.worldline.wcs.base.jpa.legacyframe.ContentTemplate;
import com.worldline.wcs.base.jpa.legacyframe.ContentTemplateRepository;
import com.worldline.wcs.base.jpa.legacyframe.ContentType;
import com.worldline.wcs.base.jpa.legacyframe.ContentTypeRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateQueryFilter;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateSaveRequest;
import com.worldline.wcs.web.templatemanagement.smstemplate.service.SmsTemplateService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class SmsTemplateServiceTest {

    @Mock
    private ContentTemplateRepository contentTemplateRepository;

    @Mock
    private ContentTypeRepository contentTypeRepository;

    @Mock
    private TmpTaskTypeAuthRepository tmpTaskTypeAuthRepository;

    @Mock
    private DataSelectorRowRepository dataSelectorRowRepository;

    @InjectMocks
    private SmsTemplateService smsTemplateService;

    @Test
    void createRejectsDuplicateTemplateId() {
        when(contentTemplateRepository.existsById("TMP00001")).thenReturn(true);

        assertThatThrownBy(() -> smsTemplateService.create(
                new SmsTemplateSaveRequest(null, "TMP00001", "首催短信", "你好", "N")))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("模板代码已存在");
    }

    @Test
    void createRejectsIllegalTemplateId() {
        assertThatThrownBy(() -> smsTemplateService.create(
                new SmsTemplateSaveRequest(null, "TMP0-001", "首催短信", "你好", "N")))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("模板代码包含非法字符");
    }

    @Test
    void createRejectsTooLongDocumentByLegacyLength() {
        String invalidDocument = "中".repeat(250);

        assertThatThrownBy(() -> smsTemplateService.create(
                new SmsTemplateSaveRequest(null, "TMP00001", "首催短信", invalidDocument, "N")))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("模板内容长度必须小于500");
    }

    @Test
    void createPersistsSmsTemplateWhenRequestIsValid() {
        when(contentTemplateRepository.existsById("TMP00001")).thenReturn(false);

        smsTemplateService.create(new SmsTemplateSaveRequest(null, "TMP00001", "首催短信", "你好", "N"));

        verify(contentTemplateRepository).save(any(ContentTemplate.class));
    }

    @Test
    void queryFiltersToSmsTemplatesAndBuildsPage() {
        when(contentTemplateRepository.findAll(
                org.mockito.ArgumentMatchers.<Specification<ContentTemplate>>any(),
                any(Pageable.class))).thenReturn(new PageImpl<>(
                List.of(contentTemplate("TMP00001", "首催短信", "1003", "N")),
                PageRequest.of(0, 10),
                1));
        when(contentTypeRepository.findById("1003")).thenReturn(Optional.of(contentType("1003", "短信")));

        var response = smsTemplateService.query(1, 10, new SmsTemplateQueryFilter("TMP", "首催"));

        assertThat(response.items()).hasSize(1);
        assertThat(response.items().get(0).contentTemplateId()).isEqualTo("TMP00001");
        assertThat(response.items().get(0).contentTypeName()).isEqualTo("短信");
        assertThat(response.first()).isTrue();
        assertThat(response.last()).isTrue();
    }

    @Test
    void updateSyncsSelectorRowName() {
        ContentTemplate template = contentTemplate("TMP00001", "旧模板", "1003", "N");
        DataSelectorRow row = new DataSelectorRow();
        row.setRowId("1");
        row.setRowResult("TMP00001");
        row.setRowResultName("旧模板");
        when(contentTemplateRepository.findById("TMP00001")).thenReturn(Optional.of(template));
        when(dataSelectorRowRepository.findByRowResult("TMP00001")).thenReturn(List.of(row));

        smsTemplateService.update(new SmsTemplateSaveRequest("TMP00001", null, "新模板", "更新内容", "Y"));

        assertThat(row.getRowResultName()).isEqualTo("新模板");
        verify(dataSelectorRowRepository).saveAll(List.of(row));
    }

    @Test
    void deleteRejectsReferencedTemplate() {
        when(contentTemplateRepository.findById("TMP00001")).thenReturn(Optional.of(contentTemplate("TMP00001", "首催短信", "1003", "N")));
        when(tmpTaskTypeAuthRepository.existsByContentTemplateId("TMP00001")).thenReturn(true);

        assertThatThrownBy(() -> smsTemplateService.delete("TMP00001"))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("无法删除");
    }

    @Test
    void preAddReturnsPlaceholderOptions() {
        when(contentTypeRepository.findById("1003")).thenReturn(Optional.of(contentType("1003", "短信")));

        var response = smsTemplateService.preAdd();

        assertThat(response.contentTypeId()).isEqualTo("1003");
        assertThat(response.defaultDisableFlag()).isEqualTo("N");
        assertThat(response.placeholderOptions()).extracting("value")
                .contains("caseId", "businessPartnerNme", "accountNbr");
    }

    @Test
    void detailRejectsNonSmsTemplate() {
        when(contentTemplateRepository.findById("TMP00001")).thenReturn(Optional.of(contentTemplate("TMP00001", "首催短信", "1001", "N")));

        assertThatThrownBy(() -> smsTemplateService.detail("TMP00001"))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("短信模板不存在");
    }

    private ContentTemplate contentTemplate(String id, String name, String contentTypeId, String disableFlag) {
        ContentTemplate template = new ContentTemplate();
        template.setContentTemplateId(id);
        template.setContentTemplateName(name);
        template.setContentType(contentTypeId);
        template.setDisableFlag(disableFlag);
        return template;
    }

    private ContentType contentType(String id, String name) {
        ContentType contentType = new ContentType();
        contentType.setContentTypeId(id);
        contentType.setContentTypeName(name);
        return contentType;
    }
}
