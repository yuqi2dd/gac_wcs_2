package com.worldline.wcs.base.jpa.task;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "TH_RU_TRACE")
public class RuTrace {

    @Id
    @Column(name = "TRACE_ID", length = 32)
    private String traceId;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseId;

    @Column(name = "TASK_ID_FROM", length = 32)
    private String taskIdFrom;

    @Column(name = "TASK_ID_TARGET", nullable = false, length = 32)
    private String taskIdTarget;

    @Column(name = "TASK_CATEGORY_ID_FROM")
    private String taskCategoryIdFrom;

    @Column(name = "TASK_CATEGORY_NAME_FROM", length = 150)
    private String taskCategoryNameFrom;

    @Column(name = "TASK_CATEGORY_ID_TARGET", nullable = false, length = 10)
    private String taskCategoryIdTarget;

    @Column(name = "TASK_CATEGORY_NAME_TARGET", length = 150)
    private String taskCategoryNameTarget;

    @Column(name = "OPERATOR_ID", nullable = false, length = 60)
    private String operatorId;

    @Column(name = "TARGET_OPERATOR", nullable = false, length = 60)
    private String targetOperator;

    @Temporal(TemporalType.DATE)
    @Column(name = "OPERATE_TIME", nullable = false)
    private Date operateTime;

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getTaskIdFrom() {
        return taskIdFrom;
    }

    public void setTaskIdFrom(String taskIdFrom) {
        this.taskIdFrom = taskIdFrom;
    }

    public String getTaskIdTarget() {
        return taskIdTarget;
    }

    public void setTaskIdTarget(String taskIdTarget) {
        this.taskIdTarget = taskIdTarget;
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

    public String getTaskCategoryIdTarget() {
        return taskCategoryIdTarget;
    }

    public void setTaskCategoryIdTarget(String taskCategoryIdTarget) {
        this.taskCategoryIdTarget = taskCategoryIdTarget;
    }

    public String getTaskCategoryNameTarget() {
        return taskCategoryNameTarget;
    }

    public void setTaskCategoryNameTarget(String taskCategoryNameTarget) {
        this.taskCategoryNameTarget = taskCategoryNameTarget;
    }

    public String getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(String operatorId) {
        this.operatorId = operatorId;
    }

    public String getTargetOperator() {
        return targetOperator;
    }

    public void setTargetOperator(String targetOperator) {
        this.targetOperator = targetOperator;
    }

    public Date getOperateTime() {
        return operateTime;
    }

    public void setOperateTime(Date operateTime) {
        this.operateTime = operateTime;
    }
}
