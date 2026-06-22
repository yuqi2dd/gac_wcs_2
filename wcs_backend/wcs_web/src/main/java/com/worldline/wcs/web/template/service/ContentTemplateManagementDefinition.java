package com.worldline.wcs.web.template.service;

public record ContentTemplateManagementDefinition(
        String contentTypeId,
        String templateDisplayName,
        boolean showDisableFlag,
        String forcedDisableFlag) {
}
