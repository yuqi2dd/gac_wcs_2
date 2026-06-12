package com.worldline.wcs.web.bizparameters.taskcategory.dto;

public class TaskCategorySaveRequest {

    private String taskCategoryId;
    private String caseTypeId;
    private String taskCategoryNameCn;
    private String taskCategoryNameEn;
    private String hangupFlag;
    private String assignMethod;
    private String assignStrategy;
    private String hand;
    private String isSysCategory;

    public String getTaskCategoryId() {
        return taskCategoryId;
    }

    public void setTaskCategoryId(String taskCategoryId) {
        this.taskCategoryId = taskCategoryId;
    }

    public String getCaseTypeId() {
        return caseTypeId;
    }

    public void setCaseTypeId(String caseTypeId) {
        this.caseTypeId = caseTypeId;
    }

    public String getTaskCategoryNameCn() {
        return taskCategoryNameCn;
    }

    public void setTaskCategoryNameCn(String taskCategoryNameCn) {
        this.taskCategoryNameCn = taskCategoryNameCn;
    }

    public String getTaskCategoryNameEn() {
        return taskCategoryNameEn;
    }

    public void setTaskCategoryNameEn(String taskCategoryNameEn) {
        this.taskCategoryNameEn = taskCategoryNameEn;
    }

    public String getHangupFlag() {
        return hangupFlag;
    }

    public void setHangupFlag(String hangupFlag) {
        this.hangupFlag = hangupFlag;
    }

    public String getAssignMethod() {
        return assignMethod;
    }

    public void setAssignMethod(String assignMethod) {
        this.assignMethod = assignMethod;
    }

    public String getAssignStrategy() {
        return assignStrategy;
    }

    public void setAssignStrategy(String assignStrategy) {
        this.assignStrategy = assignStrategy;
    }

    public String getHand() {
        return hand;
    }

    public void setHand(String hand) {
        this.hand = hand;
    }

    public String getIsSysCategory() {
        return isSysCategory;
    }

    public void setIsSysCategory(String isSysCategory) {
        this.isSysCategory = isSysCategory;
    }
}
