package com.worldline.wcs.web.templatemanagement.contenttemplate.service;

public record ContentTemplateManagementDefinition(
        String contentTypeId,
        String templateDisplayName,
        boolean showDisableFlag,
        String forcedDisableFlag) {
}
