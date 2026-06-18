package com.worldline.wcs.web.casemanager.parallelrecords.dto;

public record ParallelRecordRow(
        String caseId,
        String procInstId,
        String contractNo,
        String oldCasetype,
        String newCasetype,
        String newCategoryId,
        String newPositionId,
        String newUserId,
        String parallelUser,
        String parallelTime,
        String memo,
        String viewTaskId,
        String viewTaskCategoryId,
        String viewType,
        boolean viewable) {
}
