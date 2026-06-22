package com.worldline.wcs.web.template.smstemplate.dto;

public record SmsTemplateSaveRequest(
        String id,
        String contentTemplateId,
        String contentTemplateName,
        String contentTemplateDocument,
        String disableFlag) {
}
