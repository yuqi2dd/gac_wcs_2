package com.worldline.wcs.web.casemanager.collectiontasks.dto;

public class CollectionTaskTransferRequest {

    private String taskId;
    private String targetTaskCategoryId;
    private String targetPositionId;
    private String targetUserId;

    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }
    public String getTargetTaskCategoryId() { return targetTaskCategoryId; }
    public void setTargetTaskCategoryId(String targetTaskCategoryId) { this.targetTaskCategoryId = targetTaskCategoryId; }
    public String getTargetPositionId() { return targetPositionId; }
    public void setTargetPositionId(String targetPositionId) { this.targetPositionId = targetPositionId; }
    public String getTargetUserId() { return targetUserId; }
    public void setTargetUserId(String targetUserId) { this.targetUserId = targetUserId; }
}
