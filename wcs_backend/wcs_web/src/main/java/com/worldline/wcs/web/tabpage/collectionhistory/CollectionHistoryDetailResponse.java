package com.worldline.wcs.web.tabpage.collectionhistory;

import java.util.List;

public record CollectionHistoryDetailResponse(
        CollectionHistoryRuntimeDto runtime,
        CollectionHistoryMemoDto memo,
        List<CollectionHistoryActionCodeDto> actionCodeHistory,
        List<CollectionHistoryItemDto> collectionHistory,
        List<CollectionHistoryTaskTraceDto> taskTrace,
        boolean canViewOperator) {

    public record CollectionHistoryRuntimeDto(
            String caseId,
            String taskId,
            String taskCategoryId,
            String contractNo,
            String isCaseView,
            String userid,
            String actionCode,
            String memo,
            String collectionDate1,
            String collectionDate2) {
    }

    public record CollectionHistoryMemoDto(
            String memoId,
            String memoContent,
            String userId,
            String createTime) {
    }

    public record CollectionHistoryActionCodeDto(
            String collectionUser,
            String collectionCodeName,
            String collectionCodeComment,
            String commitDate) {
    }

    public record CollectionHistoryItemDto(
            String collectionId,
            String createDatetime,
            String contactType,
            String contactPersonCode,
            String contactPersonName,
            String collectionCodeName,
            String collectionResultCode,
            String collectionResultLabel,
            String collectionCodeComment,
            String notifyTime,
            String commitAmount,
            String commitDate,
            String contractNo,
            String collectionUser,
            String collectionComment) {
    }

    public record CollectionHistoryTaskTraceDto(
            String userId,
            String handler,
            String entrustmentUser,
            String taskCategoryId,
            String taskCategoryName,
            String positionName,
            String createType,
            String createTypeLabel,
            String createTime,
            String closedTime,
            String followUpPs) {
    }
}
