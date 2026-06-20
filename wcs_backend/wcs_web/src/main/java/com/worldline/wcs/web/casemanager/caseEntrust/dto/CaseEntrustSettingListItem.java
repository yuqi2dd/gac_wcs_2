package com.worldline.wcs.web.casemanager.caseEntrust.dto;

public record CaseEntrustSettingListItem(
        String taskId,
        String taskCategoryId,
        String taskCategoryName,
        String caseId,
        String bpName,
        String contractNo,
        String overdueDD,
        String totalODAmt,
        String stateNme,
        String cityNme,
        String cityRegion,
        String userId,
        String entrustmentUser,
        String isEntrustment) {
}
