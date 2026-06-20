package com.worldline.wcs.web.templatemanagement.smstemplate.dto;

public record SmsTemplateDetailDto(
        String contentTemplateId,
        String contentTemplateName,
        String contentTypeId,
        String contentTypeName,
        String contentTemplateDocument,
        String disableFlag) {
}
