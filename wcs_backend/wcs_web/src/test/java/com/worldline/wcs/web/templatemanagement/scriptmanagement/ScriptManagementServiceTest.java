package com.worldline.wcs.web.templatemanagement.scriptmanagement;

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
import com.worldline.wcs.web.templatemanagement.contenttemplate.service.ContentTemplateManagementService;
import com.worldline.wcs.web.templatemanagement.scriptmanagement.service.ScriptManagementService;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateQueryFilter;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateSaveRequest;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class ScriptManagementServiceTest {

    @Mock
    private ContentTemplateRepository contentTemplateRepository;

    @Mock
    private ContentTypeRepository contentTypeRepository;

    @Mock
    private TmpTaskTypeAuthRepository tmpTaskTypeAuthRepository;

    @Mock
    private DataSelectorRowRepository dataSelectorRowRepository;

    @Spy
    @InjectMocks
    private ContentTemplateManagementService contentTemplateManagementService;

    @InjectMocks
    private ScriptManagementService scriptManagementService;

    @Test
    void createForcesDisableFlagToN() {
        when(contentTemplateRepository.existsById("SCR00001")).thenReturn(false);

        scriptManagementService.create(new SmsTemplateSaveRequest(null, "SCR00001", "首催话术", "你好", "Y"));

        verify(contentTemplateRepository).save(any(ContentTemplate.class));
    }

    @Test
    void preAddHidesDisableFlagOptions() {
        when(contentTypeRepository.findById("1004")).thenReturn(Optional.of(contentType("1004", "话术")));

        var response = scriptManagementService.preAdd();

        assertThat(response.contentTypeId()).isEqualTo("1004");
        assertThat(response.defaultDisableFlag()).isEqualTo("N");
        assertThat(response.disableFlagOptions()).isEmpty();
    }

    @Test
    void queryFiltersToScriptTemplatesAndOmitsDisableFlag() {
        when(contentTemplateRepository.findAll(
                org.mockito.ArgumentMatchers.<Specification<ContentTemplate>>any(),
                any(Pageable.class))).thenReturn(new PageImpl<>(
                List.of(contentTemplate("SCR00001", "首催话术", "1004", "Y")),
                PageRequest.of(0, 10),
                1));
        when(contentTypeRepository.findById("1004")).thenReturn(Optional.of(contentType("1004", "话术")));

        var response = scriptManagementService.query(1, 10, new SmsTemplateQueryFilter("SCR", "首催"));

        assertThat(response.items()).hasSize(1);
        assertThat(response.items().get(0).contentTemplateId()).isEqualTo("SCR00001");
        assertThat(response.items().get(0).disableFlag()).isNull();
    }

    @Test
    void detailRejectsNonScriptTemplate() {
        when(contentTemplateRepository.findById("SCR00001")).thenReturn(Optional.of(contentTemplate("SCR00001", "首催话术", "1003", "N")));

        assertThatThrownBy(() -> scriptManagementService.detail("SCR00001"))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("话术模板不存在");
    }

    @Test
    void updateSyncsSelectorRowNameAndForcesDisableFlagToN() {
        ContentTemplate template = contentTemplate("SCR00001", "旧话术", "1004", "Y");
        DataSelectorRow row = new DataSelectorRow();
        row.setRowId("1");
        row.setRowResult("SCR00001");
        row.setRowResultName("旧话术");
        when(contentTemplateRepository.findById("SCR00001")).thenReturn(Optional.of(template));
        when(dataSelectorRowRepository.findByRowResult("SCR00001")).thenReturn(List.of(row));

        scriptManagementService.update(new SmsTemplateSaveRequest("SCR00001", null, "新话术", "更新内容", "Y"));

        assertThat(template.getDisableFlag()).isEqualTo("N");
        assertThat(row.getRowResultName()).isEqualTo("新话术");
        verify(dataSelectorRowRepository).saveAll(List.of(row));
    }

    @Test
    void deleteRejectsReferencedTemplate() {
        when(contentTemplateRepository.findById("SCR00001")).thenReturn(Optional.of(contentTemplate("SCR00001", "首催话术", "1004", "N")));
        when(tmpTaskTypeAuthRepository.existsByContentTemplateId("SCR00001")).thenReturn(true);

        assertThatThrownBy(() -> scriptManagementService.delete("SCR00001"))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("无法删除");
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
