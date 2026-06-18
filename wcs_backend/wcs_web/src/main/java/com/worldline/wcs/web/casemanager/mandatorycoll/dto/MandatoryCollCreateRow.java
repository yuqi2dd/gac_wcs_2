package com.worldline.wcs.web.casemanager.mandatorycoll.dto;

public record MandatoryCollCreateRow(
        String contractId,
        String contractNo,
        String businessPartnerName,
        String requestStatusDesc,
        String financialProductName,
        String viewTaskId,
        String viewTaskCategoryId,
        String viewType,
        boolean viewable) {
}
