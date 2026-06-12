package com.worldline.wcs.web.bizparameters.tabpagelink.dto;

public record TabPageLinkQueryFilter(
        String type,
        String caseTypeId,
        String taskCategoryId,
        String tabPageCode,
        String position,
        String isSme) {
}
