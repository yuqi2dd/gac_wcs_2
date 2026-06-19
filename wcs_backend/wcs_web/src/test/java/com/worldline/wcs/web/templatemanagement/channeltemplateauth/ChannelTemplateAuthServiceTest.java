package com.worldline.wcs.web.templatemanagement.channeltemplateauth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.legacycc.TmpTaskTypeAuth;
import com.worldline.wcs.base.jpa.legacycc.TmpTaskTypeAuthRepository;
import com.worldline.wcs.base.jpa.legacyframe.ContentTemplate;
import com.worldline.wcs.base.jpa.legacyframe.ContentTemplateRepository;
import com.worldline.wcs.base.jpa.legacyframe.ContentType;
import com.worldline.wcs.base.jpa.legacyframe.ContentTypeRepository;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategory;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategoryRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.templatemanagement.channeltemplateauth.dto.ChannelTemplateAuthSaveRequest;
import com.worldline.wcs.web.templatemanagement.channeltemplateauth.service.ChannelTemplateAuthService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ChannelTemplateAuthServiceTest {

    @Mock
    private TmpTaskTypeAuthRepository tmpTaskTypeAuthRepository;

    @Mock
    private TaskCategoryRepository taskCategoryRepository;

    @Mock
    private ContentTypeRepository contentTypeRepository;

    @Mock
    private ContentTemplateRepository contentTemplateRepository;

    @InjectMocks
    private ChannelTemplateAuthService channelTemplateAuthService;

    @Test
    void createRejectsDuplicateTaskCategoryAndTemplate() {
        mockValidReferences();
        when(tmpTaskTypeAuthRepository.existsByTaskCategoryIdAndContentTemplateId("T01", "TMP01"))
                .thenReturn(true);

        assertThatThrownBy(() -> channelTemplateAuthService.create(new ChannelTemplateAuthSaveRequest(null, "T01", "1001", "TMP01")))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("权限关系已存在");
    }

    @Test
    void createRejectsTemplateTypeMismatch() {
        mockTaskCategory();
        mockContentType();
        ContentTemplate template = new ContentTemplate();
        template.setContentTemplateId("TMP01");
        template.setContentTemplateName("模板A");
        template.setContentType("1003");
        when(contentTemplateRepository.findById("TMP01")).thenReturn(Optional.of(template));

        assertThatThrownBy(() -> channelTemplateAuthService.create(new ChannelTemplateAuthSaveRequest(null, "T01", "1001", "TMP01")))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("模板类型与模板名称不匹配");
    }

    @Test
    void createPersistsEntityWhenRequestIsValid() {
        mockValidReferences();
        when(tmpTaskTypeAuthRepository.existsByTaskCategoryIdAndContentTemplateId("T01", "TMP01"))
                .thenReturn(false);
        when(tmpTaskTypeAuthRepository.nextId()).thenReturn("10001");

        channelTemplateAuthService.create(new ChannelTemplateAuthSaveRequest(null, "T01", "1001", "TMP01"));

        verify(tmpTaskTypeAuthRepository).save(any(TmpTaskTypeAuth.class));
    }

    @Test
    void updateRejectsDuplicatePairOwnedByAnotherRow() {
        mockValidReferences();
        TmpTaskTypeAuth existing = new TmpTaskTypeAuth();
        existing.setId("1");
        when(tmpTaskTypeAuthRepository.findById("1")).thenReturn(Optional.of(existing));
        when(tmpTaskTypeAuthRepository.existsByTaskCategoryIdAndContentTemplateIdAndIdNot("T01", "TMP01", "1"))
                .thenReturn(true);

        assertThatThrownBy(() -> channelTemplateAuthService.update(new ChannelTemplateAuthSaveRequest("1", "T01", "1001", "TMP01")))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("权限关系已存在");
    }

    @Test
    void queryBuildsDisplayNames() {
        TmpTaskTypeAuth entity = new TmpTaskTypeAuth();
        entity.setId("1");
        entity.setTaskCategoryId("T01");
        entity.setContentTypeId("1001");
        entity.setContentTemplateId("TMP01");
        when(tmpTaskTypeAuthRepository.findAll()).thenReturn(List.of(entity));
        when(taskCategoryRepository.findByCaseTypeIdNotOrderByTaskCategoryNameCnDesc("ENDC"))
                .thenReturn(List.of(taskCategory("T01", "电催队列")));
        when(contentTypeRepository.findByContentTypeIdNotOrderByContentTypeIdAsc("1002"))
                .thenReturn(List.of(contentType("1001", "信函")));
        when(contentTemplateRepository.findAllByOrderByContentTypeAscContentTemplateIdAsc())
                .thenReturn(List.of(contentTemplate("TMP01", "首催模板", "1001")));

        var response = channelTemplateAuthService.query(1, 10);

        assertThat(response.items()).hasSize(1);
        assertThat(response.items().get(0).taskCategoryName()).isEqualTo("电催队列");
        assertThat(response.items().get(0).contentTemplateName()).isEqualTo("首催模板");
    }

    private void mockValidReferences() {
        mockTaskCategory();
        mockContentType();
        when(contentTemplateRepository.findById("TMP01")).thenReturn(Optional.of(contentTemplate("TMP01", "模板A", "1001")));
    }

    private void mockTaskCategory() {
        when(taskCategoryRepository.findById("T01")).thenReturn(Optional.of(taskCategory("T01", "电催队列")));
    }

    private void mockContentType() {
        when(contentTypeRepository.findById("1001")).thenReturn(Optional.of(contentType("1001", "信函")));
    }

    private TaskCategory taskCategory(String id, String name) {
        TaskCategory taskCategory = new TaskCategory();
        taskCategory.setTaskCategoryId(id);
        taskCategory.setTaskCategoryNameCn(name);
        taskCategory.setCaseTypeId("PHONE_COLL");
        return taskCategory;
    }

    private ContentType contentType(String id, String name) {
        ContentType contentType = new ContentType();
        contentType.setContentTypeId(id);
        contentType.setContentTypeName(name);
        return contentType;
    }

    private ContentTemplate contentTemplate(String id, String name, String contentTypeId) {
        ContentTemplate contentTemplate = new ContentTemplate();
        contentTemplate.setContentTemplateId(id);
        contentTemplate.setContentTemplateName(name);
        contentTemplate.setContentType(contentTypeId);
        return contentTemplate;
    }
}
