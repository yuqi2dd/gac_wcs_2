package com.worldline.wcs.web.bizparameters.taskcategory.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "TH_TASK_CATEGORY")
public class TaskCategory {

    @Id
    @Column(name = "TASK_CATEGORY_ID", nullable = false, length = 10)
    private String taskCategoryId;

    @Column(name = "CASE_TYPE_ID")
    private String caseTypeId;

    @Column(name = "TASK_CATEGORY_NAME_CN")
    private String taskCategoryNameCn;

    @Column(name = "TASK_CATEGORY_NAME_EN")
    private String taskCategoryNameEn;

    @Column(name = "HANGUP_FLAG")
    private String hangupFlag;

    @Column(name = "ASSIGN_METHOD")
    private String assignMethod;

    @Column(name = "ASSIGN_STRATEGY")
    private String assignStrategy;

    @Column(name = "HAND")
    private String hand;

    @Column(name = "IS_SYS_CATEGORY")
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
