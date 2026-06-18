package com.worldline.wcs.base.jpa.outsource;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "PM_OUTSOURCE_CASE_HS")
public class OutsourceCaseHs {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseId;

    @Column(name = "TASK_CATEGORY_ID", nullable = false, length = 10)
    private String taskCategoryId;

    @Column(name = "TASK_ID", length = 32)
    private String taskId;

    @Column(name = "OUTSOURCE_TIMES", nullable = false)
    private Long outsourceTimes;

    @Column(name = "HAND", nullable = false, length = 1)
    private String hand;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "DUE_DATE")
    private Date dueDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "PLAC_DATE")
    private Date placDate;

@Column(name = "PLAC_AMOUNT")
    private Double placAmount;

    @Column(name = "PLAC_TYPE", length = 1)
    private String placType;

    @Column(name = "STATUS", length = 1)
    private String status;

    @Column(name = "SUSTAINED_DAYS")
    private Long sustainedDays;

    @Column(name = "POSITION_ID", length = 10)
    private String positionId;

    @Column(name = "USER_ID")
    private String userId;

    @Column(name = "AGENT_CODE", length = 10)
    private String agentCode;

    @Column(name = "LAST_ASSIGNED_AGENT_CODE", length = 10)
    private String lastAssignedAgentCode;

    @Column(name = "OPERATOR")
    private String operator;

    @Column(name = "CONTRACT_NO", nullable = false, length = 20)
    private String contractNo;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "REAL_DUE_DATE")
    private Date realDueDate;

    @Column(name = "assign_Overdue_DD")
    private Integer assignOverdueDD;

    @Column(name = "assign_Person", length = 255)
    private String assignPerson;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "SYS_PLAC_DATE")
    private Date sysPlacDate;

    @Column(name = "ASSIGN_M2_RISK_LEVEL", length = 20)
    private String assignM2RiskLevel;

    @Column(name = "ASSIGN_ET_AMT", precision = 18)
    private BigDecimal assignEtAmt;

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

    public Long getOutsourceTimes() {
        return outsourceTimes;
    }

    public void setOutsourceTimes(Long outsourceTimes) {
        this.outsourceTimes = outsourceTimes;
    }

    public String getHand() {
        return hand;
    }

    public void setHand(String hand) {
        this.hand = hand;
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

    public Double getPlacAmount() {
        return placAmount;
    }

    public void setPlacAmount(Double placAmount) {
        this.placAmount = placAmount;
    }

    public String getPlacType() {
        return placType;
    }

    public void setPlacType(String placType) {
        this.placType = placType;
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

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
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

    public Date getSysPlacDate() {
        return sysPlacDate;
    }

    public void setSysPlacDate(Date sysPlacDate) {
        this.sysPlacDate = sysPlacDate;
    }

    public String getAssignM2RiskLevel() {
        return assignM2RiskLevel;
    }

    public void setAssignM2RiskLevel(String assignM2RiskLevel) {
        this.assignM2RiskLevel = assignM2RiskLevel;
    }

    public BigDecimal getAssignEtAmt() {
        return assignEtAmt;
    }

    public void setAssignEtAmt(BigDecimal assignEtAmt) {
        this.assignEtAmt = assignEtAmt;
    }
}
