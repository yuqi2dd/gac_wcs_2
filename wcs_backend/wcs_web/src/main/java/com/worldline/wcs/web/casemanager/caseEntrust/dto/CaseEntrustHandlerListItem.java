package com.worldline.wcs.web.casemanager.caseEntrust.dto;

public record CaseEntrustHandlerListItem(
        String taskId,
        String taskCategoryId,
        String taskCategoryName,
        String caseId,
        String contractId,
        String contractNo,
        String bpName,
        String overdueDD,
        String totalODAmt,
        String stateNme,
        String cityNme,
        String cityRegion,
        String entrustmentUser,
        String createTime) {
}
