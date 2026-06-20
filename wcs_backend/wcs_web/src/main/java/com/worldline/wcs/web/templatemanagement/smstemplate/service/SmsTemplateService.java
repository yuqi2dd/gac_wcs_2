package com.worldline.wcs.web.templatemanagement.smstemplate.service;

import com.worldline.wcs.web.templatemanagement.contenttemplate.service.ContentTemplateManagementDefinition;
import com.worldline.wcs.web.templatemanagement.contenttemplate.service.ContentTemplateManagementService;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateDetailDto;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplatePreloadResponse;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateQueryFilter;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateQueryResponse;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateSaveRequest;
import org.springframework.stereotype.Service;

@Service
public class SmsTemplateService {

    private static final ContentTemplateManagementDefinition SMS_TEMPLATE_DEFINITION =
            new ContentTemplateManagementDefinition("1003", "短信模板", true, null);

    private final ContentTemplateManagementService contentTemplateManagementService;

    public SmsTemplateService(ContentTemplateManagementService contentTemplateManagementService) {
        this.contentTemplateManagementService = contentTemplateManagementService;
    }

    public SmsTemplateQueryResponse query(Integer page, Integer size, SmsTemplateQueryFilter filter) {
        return contentTemplateManagementService.query(SMS_TEMPLATE_DEFINITION, page, size, filter);
    }

    public SmsTemplatePreloadResponse preAdd() {
        return contentTemplateManagementService.preAdd(SMS_TEMPLATE_DEFINITION);
    }

    public SmsTemplatePreloadResponse preUpdate(String id) {
        return contentTemplateManagementService.preUpdate(SMS_TEMPLATE_DEFINITION, id);
    }

    public SmsTemplateDetailDto detail(String id) {
        return contentTemplateManagementService.detail(SMS_TEMPLATE_DEFINITION, id);
    }

    public void create(SmsTemplateSaveRequest request) {
        contentTemplateManagementService.create(SMS_TEMPLATE_DEFINITION, request);
    }

    public void update(SmsTemplateSaveRequest request) {
        contentTemplateManagementService.update(SMS_TEMPLATE_DEFINITION, request);
    }

    public void delete(String id) {
        contentTemplateManagementService.delete(SMS_TEMPLATE_DEFINITION, id);
    }
}
