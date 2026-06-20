package com.worldline.wcs.web.templatemanagement.scriptmanagement.service;

import com.worldline.wcs.web.templatemanagement.contenttemplate.service.ContentTemplateManagementDefinition;
import com.worldline.wcs.web.templatemanagement.contenttemplate.service.ContentTemplateManagementService;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateDetailDto;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplatePreloadResponse;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateQueryFilter;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateQueryResponse;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateSaveRequest;
import org.springframework.stereotype.Service;

@Service
public class ScriptManagementService {

    private static final ContentTemplateManagementDefinition SCRIPT_MANAGEMENT_DEFINITION =
            new ContentTemplateManagementDefinition("1004", "话术模板", false, "N");

    private final ContentTemplateManagementService contentTemplateManagementService;

    public ScriptManagementService(ContentTemplateManagementService contentTemplateManagementService) {
        this.contentTemplateManagementService = contentTemplateManagementService;
    }

    public SmsTemplateQueryResponse query(Integer page, Integer size, SmsTemplateQueryFilter filter) {
        return contentTemplateManagementService.query(SCRIPT_MANAGEMENT_DEFINITION, page, size, filter);
    }

    public SmsTemplatePreloadResponse preAdd() {
        return contentTemplateManagementService.preAdd(SCRIPT_MANAGEMENT_DEFINITION);
    }

    public SmsTemplatePreloadResponse preUpdate(String id) {
        return contentTemplateManagementService.preUpdate(SCRIPT_MANAGEMENT_DEFINITION, id);
    }

    public SmsTemplateDetailDto detail(String id) {
        return contentTemplateManagementService.detail(SCRIPT_MANAGEMENT_DEFINITION, id);
    }

    public void create(SmsTemplateSaveRequest request) {
        contentTemplateManagementService.create(SCRIPT_MANAGEMENT_DEFINITION, request);
    }

    public void update(SmsTemplateSaveRequest request) {
        contentTemplateManagementService.update(SCRIPT_MANAGEMENT_DEFINITION, request);
    }

    public void delete(String id) {
        contentTemplateManagementService.delete(SCRIPT_MANAGEMENT_DEFINITION, id);
    }
}
