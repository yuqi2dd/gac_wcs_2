package com.worldline.wcs.base.jpa.litiga;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "PM_LITIGA_CASE_HS")
public class LitigaCaseHs {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseId;

    @Column(name = "TASK_CATEGORY_ID", nullable = false, length = 10)
    private String taskCategoryId;

    @Column(name = "TASK_ID", nullable = false, length = 32)
    private String taskId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "DUE_DATE")
    private Date dueDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "PLAC_DATE")
    private Date placDate;

    @Column(name = "STATUS", length = 1)
    private String status;

    @Column(name = "SUSTAINED_DAYS")
    private Long sustainedDays;

    @Column(name = "POSITION_ID", length = 10)
    private String positionId;

    @Column(name = "AGENT_CODE", length = 10)
    private String agentCode;

    @Column(name = "LAST_ASSIGNED_AGENT_CODE", length = 10)
    private String lastAssignedAgentCode;

    @Column(name = "OPERATOR")
    private String operator;

    @Column(name = "CONTRACT_NO", nullable = false, length = 20)
    private String contractNo;

    @Column(name = "USER_ID")
    private String userId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "REAL_DUE_DATE")
    private Date realDueDate;

    @Column(name = "assign_Overdue_DD")
    private Integer assignOverdueDD;

    @Column(name = "assign_Person", length = 255)
    private String assignPerson;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getTaskCategoryId() {
        return taskCategoryId;
    }

    public void setTaskCategoryId(String taskCategoryId) {
        this.taskCategoryId = taskCategoryId;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public Date getPlacDate() {
        return placDate;
    }

    public void setPlacDate(Date placDate) {
        this.placDate = placDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getSustainedDays() {
        return sustainedDays;
    }

    public void setSustainedDays(Long sustainedDays) {
        this.sustainedDays = sustainedDays;
    }

    public String getPositionId() {
        return positionId;
    }

    public void setPositionId(String positionId) {
        this.positionId = positionId;
    }

    public String getAgentCode() {
        return agentCode;
    }

    public void setAgentCode(String agentCode) {
        this.agentCode = agentCode;
    }

    public String getLastAssignedAgentCode() {
        return lastAssignedAgentCode;
    }

    public void setLastAssignedAgentCode(String lastAssignedAgentCode) {
        this.lastAssignedAgentCode = lastAssignedAgentCode;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Date getRealDueDate() {
        return realDueDate;
    }

    public void setRealDueDate(Date realDueDate) {
        this.realDueDate = realDueDate;
    }

    public Integer getAssignOverdueDD() {
        return assignOverdueDD;
    }

    public void setAssignOverdueDD(Integer assignOverdueDD) {
        this.assignOverdueDD = assignOverdueDD;
    }

    public String getAssignPerson() {
        return assignPerson;
    }

    public void setAssignPerson(String assignPerson) {
        this.assignPerson = assignPerson;
    }
}
