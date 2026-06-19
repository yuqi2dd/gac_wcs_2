package com.worldline.wcs.web.templatemanagement.channeltemplateauth.dto;

public record ChannelTemplateAuthListItem(
        String id,
        String taskCategoryId,
        String taskCategoryName,
        String contentTypeId,
        String contentTypeName,
        String contentTemplateId,
        String contentTemplateName) {
}
