package com.worldline.wcs.web.templatemanagement.smstemplate.dto;

public record SmsTemplateListItem(
        String contentTemplateId,
        String contentTemplateName,
        String contentTypeId,
        String contentTypeName,
        String disableFlag) {
}
