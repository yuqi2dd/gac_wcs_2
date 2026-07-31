package com.worldline.wcs.web.casemanager.collectiontasks.dto;

/**
 * 任务转发提交参数。
 * lastUpdateTime 为打开弹窗时源任务的 LAST_UPDATE_TIME，用于防并发。
 */
public class CollectionTaskTransferRequest {

    private String taskId;
    private String targetTaskCategoryId;
    private String targetPositionId;
    private String targetUserId;
    /** 打开转发弹窗时的源任务最后更新时间，格式 yyyy-MM-dd HH:mm:ss */
    private String lastUpdateTime;

    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }
    public String getTargetTaskCategoryId() { return targetTaskCategoryId; }
    public void setTargetTaskCategoryId(String targetTaskCategoryId) { this.targetTaskCategoryId = targetTaskCategoryId; }
    public String getTargetPositionId() { return targetPositionId; }
    public void setTargetPositionId(String targetPositionId) { this.targetPositionId = targetPositionId; }
    public String getTargetUserId() { return targetUserId; }
    public void setTargetUserId(String targetUserId) { this.targetUserId = targetUserId; }
    public String getLastUpdateTime() { return lastUpdateTime; }
    public void setLastUpdateTime(String lastUpdateTime) { this.lastUpdateTime = lastUpdateTime; }
}
