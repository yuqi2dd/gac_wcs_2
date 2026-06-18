package com.worldline.wcs.base.jpa.portfolio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@IdClass(LitigPortfolioId.class)
@Table(name = "LITIG_PORTFOLIO")
public class LitigPortfolio {

    @Id
    @Column(name = "TASK_ID", length = 64)
    private String taskId;

    @Id
    @Column(name = "STAGE")
    private Integer stage;

    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "PORTFOLIO_TIME")
    private Date portfolioTime;

    @Column(name = "THE_AGENT", length = 64)
    private String theAgent;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ASSIGN_TIME")
    private Date assignTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CHECK_TIME")
    private Date checkTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "PTP_DUE_DATE")
    private Date ptpDueDate;

@Column(name = "PTP_AMOUNT")
    private Double ptpAmount;

    @Column(name = "OD_DAYS")
    private Long odDays;

@Column(name = "OD_AMOUNT")
    private Double odAmount;

@Column(name = "RET_AMOUNT")
    private Double retAmount;

@Column(name = "RET_AMOUNT_SUM")
    private Double retAmountSum;

    @Column(name = "LITIG_FILE_SUBMITTED", length = 2)
    private String litigFileSubmitted;

    @Column(name = "LITIG_REGISTERED", length = 2)
    private String litigRegistered;

    @Column(name = "COURT_SESSION_OPENED", length = 2)
    private String courtSessionOpened;

    @Column(name = "LITIG_ADJUDICATED", length = 1)
    private String litigAdjudicated;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "LITIG_ADJU_TIME")
    private Date litigAdjuTime;

    @Column(name = "EXE_FILE_SUBMITTED", length = 2)
    private String exeFileSubmitted;

    @Column(name = "EXECUTION_REGISTERED", length = 2)
    private String executionRegistered;

    @Column(name = "EXCECUTION_ADJUDICATED", length = 1)
    private String excecutionAdjudicated;

    @Column(name = "OTHER_ITEMS", length = 1000)
    private String otherItems;

    @Column(name = "COMMUNICATION_INFO", length = 500)
    private String communicationInfo;

    @Column(name = "NEXT_ACTION", length = 1000)
    private String nextAction;

    @Column(name = "OTHER_INFO", length = 1000)
    private String otherInfo;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATE_TIME")
    private Date updateTime;

    @Column(name = "UPDATE_BY", length = 64)
    private String updateBy;

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public Integer getStage() {
        return stage;
    }

    public void setStage(Integer stage) {
        this.stage = stage;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public Date getPortfolioTime() {
        return portfolioTime;
    }

    public void setPortfolioTime(Date portfolioTime) {
        this.portfolioTime = portfolioTime;
    }

    public String getTheAgent() {
        return theAgent;
    }

    public void setTheAgent(String theAgent) {
        this.theAgent = theAgent;
    }

    public Date getAssignTime() {
        return assignTime;
    }

    public void setAssignTime(Date assignTime) {
        this.assignTime = assignTime;
    }

    public Date getCheckTime() {
        return checkTime;
    }

    public void setCheckTime(Date checkTime) {
        this.checkTime = checkTime;
    }

    public Date getPtpDueDate() {
        return ptpDueDate;
    }

    public void setPtpDueDate(Date ptpDueDate) {
        this.ptpDueDate = ptpDueDate;
    }

    public Double getPtpAmount() {
        return ptpAmount;
    }

    public void setPtpAmount(Double ptpAmount) {
        this.ptpAmount = ptpAmount;
    }

    public Long getOdDays() {
        return odDays;
    }

    public void setOdDays(Long odDays) {
        this.odDays = odDays;
    }

    public Double getOdAmount() {
        return odAmount;
    }

    public void setOdAmount(Double odAmount) {
        this.odAmount = odAmount;
    }

    public Double getRetAmount() {
        return retAmount;
    }

    public void setRetAmount(Double retAmount) {
        this.retAmount = retAmount;
    }

    public Double getRetAmountSum() {
        return retAmountSum;
    }

    public void setRetAmountSum(Double retAmountSum) {
        this.retAmountSum = retAmountSum;
    }

    public String getLitigFileSubmitted() {
        return litigFileSubmitted;
    }

    public void setLitigFileSubmitted(String litigFileSubmitted) {
        this.litigFileSubmitted = litigFileSubmitted;
    }

    public String getLitigRegistered() {
        return litigRegistered;
    }

    public void setLitigRegistered(String litigRegistered) {
        this.litigRegistered = litigRegistered;
    }

    public String getCourtSessionOpened() {
        return courtSessionOpened;
    }

    public void setCourtSessionOpened(String courtSessionOpened) {
        this.courtSessionOpened = courtSessionOpened;
    }

    public String getLitigAdjudicated() {
        return litigAdjudicated;
    }

    public void setLitigAdjudicated(String litigAdjudicated) {
        this.litigAdjudicated = litigAdjudicated;
    }

    public Date getLitigAdjuTime() {
        return litigAdjuTime;
    }

    public void setLitigAdjuTime(Date litigAdjuTime) {
        this.litigAdjuTime = litigAdjuTime;
    }

    public String getExeFileSubmitted() {
        return exeFileSubmitted;
    }

    public void setExeFileSubmitted(String exeFileSubmitted) {
        this.exeFileSubmitted = exeFileSubmitted;
    }

    public String getExecutionRegistered() {
        return executionRegistered;
    }

    public void setExecutionRegistered(String executionRegistered) {
        this.executionRegistered = executionRegistered;
    }

    public String getExcecutionAdjudicated() {
        return excecutionAdjudicated;
    }

    public void setExcecutionAdjudicated(String excecutionAdjudicated) {
        this.excecutionAdjudicated = excecutionAdjudicated;
    }

    public String getOtherItems() {
        return otherItems;
    }

    public void setOtherItems(String otherItems) {
        this.otherItems = otherItems;
    }

    public String getCommunicationInfo() {
        return communicationInfo;
    }

    public void setCommunicationInfo(String communicationInfo) {
        this.communicationInfo = communicationInfo;
    }

    public String getNextAction() {
        return nextAction;
    }

    public void setNextAction(String nextAction) {
        this.nextAction = nextAction;
    }

    public String getOtherInfo() {
        return otherInfo;
    }

    public void setOtherInfo(String otherInfo) {
        this.otherInfo = otherInfo;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public String getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy;
    }
}
