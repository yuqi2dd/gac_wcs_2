package com.worldline.wcs.web.casemanager.taskreassign.dto;

public record TaskReassignRow(
        String taskId,
        String businessPartnerName,
        Integer overdueDays,
        String totalOverdueAmount,
        String contractNo,
        String taskCategoryName,
        String stateName,
        String cityName,
        String regionName,
        String taskUserOrPositionName,
        String lastCollectionCode,
        String followUpPsName) {
}
