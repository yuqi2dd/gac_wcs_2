package com.worldline.wcs.web.template.channeltemplateauth.dto;

public record ChannelTemplateAuthSaveRequest(
        String id,
        String taskCategoryId,
        String contentTypeId,
        String contentTemplateId) {
}
