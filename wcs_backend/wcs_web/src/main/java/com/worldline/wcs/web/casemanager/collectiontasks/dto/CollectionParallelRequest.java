package com.worldline.wcs.web.casemanager.collectiontasks.dto;

/**
 * 任务详情发起并行催收请求。
 */
public class CollectionParallelRequest {

    private String stage;
    private String targetTaskCategoryId;
    private String targetPositionId;
    private String targetUserId;
    private String memo;

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }

    public String getTargetTaskCategoryId() {
        return targetTaskCategoryId;
    }

    public void setTargetTaskCategoryId(String targetTaskCategoryId) {
        this.targetTaskCategoryId = targetTaskCategoryId;
    }

    public String getTargetPositionId() {
        return targetPositionId;
    }

    public void setTargetPositionId(String targetPositionId) {
        this.targetPositionId = targetPositionId;
    }

    public String getTargetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(String targetUserId) {
        this.targetUserId = targetUserId;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }
}
