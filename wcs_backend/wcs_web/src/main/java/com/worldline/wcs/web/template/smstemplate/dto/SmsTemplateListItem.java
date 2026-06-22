package com.worldline.wcs.web.template.smstemplate.dto;

public record SmsTemplateListItem(
        String contentTemplateId,
        String contentTemplateName,
        String contentTypeId,
        String contentTypeName,
        String disableFlag) {
}
