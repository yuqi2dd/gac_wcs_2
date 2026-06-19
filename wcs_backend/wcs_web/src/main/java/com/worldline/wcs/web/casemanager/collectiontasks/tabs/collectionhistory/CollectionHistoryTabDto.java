package com.worldline.wcs.web.casemanager.collectiontasks.tabs.collectionhistory;

import java.util.List;

public record CollectionHistoryTabDto(
        CollectionHistoryFilter filter,
        CollectionHistoryMemoDto memo,
        boolean taskTraceVisible,
        List<CollectionHistoryTaskTraceRow> taskTrace,
        List<CollectionHistoryActionCodeRow> actionCodes,
        List<CollectionHistoryRow> collectionHistory) {

    public record CollectionHistoryFilter(
            String caseId,
            String userIdKeyword,
            String actionCodeKeyword,
            String memoKeyword,
            String collectionDateFrom,
            String collectionDateTo) {
    }

    public record CollectionHistoryMemoDto(
            String memoContent,
            String userId,
            String userName,
            String createTime) {
    }

    public record CollectionHistoryTaskTraceRow(
            String userId,
            String actualHandler,
            String entrustmentUser,
            String taskCategoryId,
            String taskCategoryName,
            String positionName,
            String taskType,
            String createTime,
            String closedTime) {
    }

    public record CollectionHistoryActionCodeRow(
            String collectionUser,
            String collectionCodeName,
            String collectionCodeComment,
            String commitDate) {
    }

    public record CollectionHistoryRow(
            String collectionDate,
            String contactType,
            String contactPerson,
            String collectionCode,
            String collectionResult,
            String collectionCodeComment,
            String notifyTime,
            String commitAmount,
            String commitDate,
            String contractNo,
            String collectionUser,
            String collectionComment) {
    }
}
