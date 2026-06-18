package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "PM_AGENT_CASE")
public class AgentCase {

    @Id
    @Column(name = "AGENT_CASE_ID")
    private Integer agentCaseId;

    @Column(name = "AGENT_SEQ", length = 18)
    private String agentSeq;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseId;

    @Column(name = "TASK_TYPE_ID", length = 10)
    private String taskTypeId;

    @Column(name = "city_Cde", length = 5)
    private String cityCode;

    @Column(name = "HAND", nullable = false)
    private Integer hand;

    @Column(name = "HAND3", nullable = false)
    private Integer hand3;

    @Column(name = "OTHER_FEE", precision = 15)
    private BigDecimal otherFee;

    @Column(name = "PLAC_AMT", precision = 18, scale = 5)
    private BigDecimal placAmt;

    @Temporal(TemporalType.DATE)
    @Column(name = "DUE_DATE")
    private Date dueDate;

    @Column(name = "AGENT_STATUS", length = 1)
    private String agentStatus;

    @Temporal(TemporalType.DATE)
    @Column(name = "PLAC_DATE")
    private Date placDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "REBACK_DATE")
    private Date rebackDate;

    @Column(name = "REBACK_AMT", precision = 18, scale = 5)
    private BigDecimal rebackAmt;

    @Column(name = "REBACK_CODE", length = 4)
    private String rebackCode;

    @Column(name = "REBACK_REASON", length = 30)
    private String rebackReason;

    @Column(name = "REBACK_COMMENT", length = 1024)
    private String rebackComment;

    @Column(name = "TASK_ID", length = 20)
    private String taskId;

    @Column(name = "AGENT_ID", length = 10)
    private String agentId;

    @Column(name = "BATCHNUMBER", nullable = true, length = 50)
    private String batchNumber;

    @Column(name = "CUSTNBR", length = 16)
    private String custNbr;

    @Column(name = "state_Cde", length = 5)
    private String stateCode;

    @Column(name = "OD_DAYS", nullable = true)
    private Integer odDays;

    public Integer getAgentCaseId() {
        return agentCaseId;
    }

    public void setAgentCaseId(Integer agentCaseId) {
        this.agentCaseId = agentCaseId;
    }

    public String getAgentSeq() {
        return agentSeq;
    }

    public void setAgentSeq(String agentSeq) {
        this.agentSeq = agentSeq;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getTaskTypeId() {
        return taskTypeId;
    }

    public void setTaskTypeId(String taskTypeId) {
        this.taskTypeId = taskTypeId;
    }

    public String getCityCode() {
        return cityCode;
    }

    public void setCityCode(String cityCode) {
        this.cityCode = cityCode;
    }

    public Integer getHand() {
        return hand;
    }

    public void setHand(Integer hand) {
        this.hand = hand;
    }

    public Integer getHand3() {
        return hand3;
    }

    public void setHand3(Integer hand3) {
        this.hand3 = hand3;
    }

    public BigDecimal getOtherFee() {
        return otherFee;
    }

    public void setOtherFee(BigDecimal otherFee) {
        this.otherFee = otherFee;
    }

    public BigDecimal getPlacAmt() {
        return placAmt;
    }

    public void setPlacAmt(BigDecimal placAmt) {
        this.placAmt = placAmt;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public String getAgentStatus() {
        return agentStatus;
    }

    public void setAgentStatus(String agentStatus) {
        this.agentStatus = agentStatus;
    }

    public Date getPlacDate() {
        return placDate;
    }

    public void setPlacDate(Date placDate) {
        this.placDate = placDate;
    }

    public Date getRebackDate() {
        return rebackDate;
    }

    public void setRebackDate(Date rebackDate) {
        this.rebackDate = rebackDate;
    }

    public BigDecimal getRebackAmt() {
        return rebackAmt;
    }

    public void setRebackAmt(BigDecimal rebackAmt) {
        this.rebackAmt = rebackAmt;
    }

    public String getRebackCode() {
        return rebackCode;
    }

    public void setRebackCode(String rebackCode) {
        this.rebackCode = rebackCode;
    }

    public String getRebackReason() {
        return rebackReason;
    }

    public void setRebackReason(String rebackReason) {
        this.rebackReason = rebackReason;
    }

    public String getRebackComment() {
        return rebackComment;
    }

    public void setRebackComment(String rebackComment) {
        this.rebackComment = rebackComment;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getAgentId() {
        return agentId;
    }

    public void setAgentId(String agentId) {
        this.agentId = agentId;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    public String getCustNbr() {
        return custNbr;
    }

    public void setCustNbr(String custNbr) {
        this.custNbr = custNbr;
    }

    public String getStateCode() {
        return stateCode;
    }

    public void setStateCode(String stateCode) {
        this.stateCode = stateCode;
    }

    public Integer getOdDays() {
        return odDays;
    }

    public void setOdDays(Integer odDays) {
        this.odDays = odDays;
    }

}
