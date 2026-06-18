package com.worldline.wcs.base.jpa.task;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "TH_RU_TASK")
public class RuTask {

    @Id
    @Column(name = "TASK_ID")
    private String taskId;

    @Column(name = "TASK_CATEGORY_ID")
    private String taskCategoryId;

    @Column(name = "TASK_CATEGORY_NAME")
    private String taskCategoryName;

    @Column(name = "CASE_ID")
    private String caseId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_TIME")
    private Date createTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "DUE_TIME")
    private Date dueTime;

    @Column(name = "HANDLER")
    private String handler;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "LAST_UPDATE_TIME")
    private Date lastUpdateTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CLOSED_TIME")
    private Date closedTime;

    @Column(name = "TASK_CATEGORY_ID_FROM")
    private String taskCategoryIdFrom;

    @Column(name = "TASK_CATEGORY_NAME_FROM")
    private String taskCategoryNameFrom;

    @Column(name = "CREATE_TYPE")
    private String createType;

    @Column(name = "POSITION_ID")
    private String positionId;

    @Column(name = "USER_ID")
    private String userId;

    @Column(name = "IS_ENTRUSTMENT")
    private String isentrustment;

    @Column(name = "STATUS")
    private String status;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "APPOINT_DATE")
    private Date appointDate;

    @Column(name = "follow_up_ps")
    private String followUpPs;

    @Column(name = "close_by")
    private String closeBy;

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

    public String getTaskCategoryName() {
        return taskCategoryName;
    }

    public void setTaskCategoryName(String taskCategoryName) {
        this.taskCategoryName = taskCategoryName;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getDueTime() {
        return dueTime;
    }

    public void setDueTime(Date dueTime) {
        this.dueTime = dueTime;
    }

    public String getHandler() {
        return handler;
    }

    public void setHandler(String handler) {
        this.handler = handler;
    }

    public Date getLastUpdateTime() {
        return lastUpdateTime;
    }

    public void setLastUpdateTime(Date lastUpdateTime) {
        this.lastUpdateTime = lastUpdateTime;
    }

    public Date getClosedTime() {
        return closedTime;
    }

    public void setClosedTime(Date closedTime) {
        this.closedTime = closedTime;
    }

    public String getTaskCategoryIdFrom() {
        return taskCategoryIdFrom;
    }

    public void setTaskCategoryIdFrom(String taskCategoryIdFrom) {
        this.taskCategoryIdFrom = taskCategoryIdFrom;
    }

    public String getTaskCategoryNameFrom() {
        return taskCategoryNameFrom;
    }

    public void setTaskCategoryNameFrom(String taskCategoryNameFrom) {
        this.taskCategoryNameFrom = taskCategoryNameFrom;
    }

    public String getCreateType() {
        return createType;
    }

    public void setCreateType(String createType) {
        this.createType = createType;
    }

    public String getPositionId() {
        return positionId;
    }

    public void setPositionId(String positionId) {
        this.positionId = positionId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getIsentrustment() {
        return isentrustment;
    }

    public void setIsentrustment(String isentrustment) {
        this.isentrustment = isentrustment;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getAppointDate() {
        return appointDate;
    }

    public void setAppointDate(Date appointDate) {
        this.appointDate = appointDate;
    }

    public String getFollowUpPs() {
        return followUpPs;
    }

    public void setFollowUpPs(String followUpPs) {
        this.followUpPs = followUpPs;
    }

    public String getCloseBy() {
        return closeBy;
    }

    public void setCloseBy(String closeBy) {
        this.closeBy = closeBy;
    }
}
