package com.worldline.wcs.web.templatemanagement.channeltemplateauth.dto;

public record ChannelTemplateAuthSaveRequest(
        String id,
        String taskCategoryId,
        String contentTypeId,
        String contentTemplateId) {
}
