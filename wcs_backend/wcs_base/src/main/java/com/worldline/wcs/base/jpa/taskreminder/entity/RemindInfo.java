package com.worldline.wcs.base.jpa.taskreminder.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "BD_REMIND_INFO")
public class RemindInfo {

    @Id
    @Column(name = "REMIND_ID")
    private String remindId;

    @Column(name = "CASE_ID")
    private String caseId;

    @Column(name = "TASK_ID")
    private String taskId;

    @Column(name = "TASK_CATEGORY_ID")
    private String taskCategoryId;

    @Column(name = "USER_ID")
    private String userId;

    @Column(name = "CREATE_DATE")
    private LocalDateTime createDate;

    @Column(name = "CONTENT")
    private String content;

    @Column(name = "REMIND_TYPE")
    private String remindType;

    @Column(name = "STATUS")
    private String status;

    @Column(name = "HANDLE_DATE")
    private LocalDateTime handleDate;

    @Column(name = "POSITION_ID")
    private String positionId;

    @Column(name = "MODULE_TYPE")
    private String moduleType;

    @Column(name = "SMS_ISSEND")
    private String smsIssend;

    @Column(name = "TASK_POSITION_ID")
    private String taskPositionId;

    public String getRemindId() {
        return remindId;
    }

    public void setRemindId(String remindId) {
        this.remindId = remindId;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getTaskCategoryId() {
        return taskCategoryId;
    }

    public void setTaskCategoryId(String taskCategoryId) {
        this.taskCategoryId = taskCategoryId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public LocalDateTime getCreateDate() {
        return createDate;
    }

    public void setCreateDate(LocalDateTime createDate) {
        this.createDate = createDate;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getRemindType() {
        return remindType;
    }

    public void setRemindType(String remindType) {
        this.remindType = remindType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getHandleDate() {
        return handleDate;
    }

    public void setHandleDate(LocalDateTime handleDate) {
        this.handleDate = handleDate;
    }

    public String getPositionId() {
        return positionId;
    }

    public void setPositionId(String positionId) {
        this.positionId = positionId;
    }

    public String getModuleType() {
        return moduleType;
    }

    public void setModuleType(String moduleType) {
        this.moduleType = moduleType;
    }

    public String getSmsIssend() {
        return smsIssend;
    }

    public void setSmsIssend(String smsIssend) {
        this.smsIssend = smsIssend;
    }

    public String getTaskPositionId() {
        return taskPositionId;
    }

    public void setTaskPositionId(String taskPositionId) {
        this.taskPositionId = taskPositionId;
    }
}
