package com.worldline.wcs.web.casemanager.taskreassign.dto;

public record TaskReassignQueryRequest(
        String caseType,
        String bpName,
        String province,
        String city,
        String region,
        String taskUser,
        String psName,
        String overdueDaysStart,
        String overdueDaysEnd,
        String overdueAmountStart,
        String overdueAmountEnd,
        String lastActionCode,
        String contractNo) {
}
