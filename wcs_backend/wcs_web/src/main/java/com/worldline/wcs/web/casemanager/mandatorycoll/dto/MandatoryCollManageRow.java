package com.worldline.wcs.web.casemanager.mandatorycoll.dto;

public record MandatoryCollManageRow(
        String contractId,
        String contractNo,
        String businessPartnerName,
        String requestStatusDesc,
        String financialProductName,
        String stageTag,
        String outTag,
        String inCase,
        String inTime,
        String updateTime,
        String updateUser,
        String viewTaskId,
        String viewTaskCategoryId,
        String viewType,
        boolean viewable) {
}
