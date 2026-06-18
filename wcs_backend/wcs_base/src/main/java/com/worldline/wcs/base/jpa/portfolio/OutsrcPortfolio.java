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
@IdClass(OutsrcPortfolioId.class)
@Table(name = "OUTSRC_PORTFOLIO")
public class OutsrcPortfolio {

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
    @Column(name = "CFV_TIME")
    private Date cfvTime;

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

    @Column(name = "CFV_ADDR_TYPE", length = 16)
    private String cfvAddrType;

    @Column(name = "ADDR_VALID", length = 16)
    private String addrValid;

    @Column(name = "MET_CUSTOMER", length = 16)
    private String metCustomer;

    @Column(name = "SAW_CAR", length = 8)
    private String sawCar;

    @Column(name = "ADDR_OF_CAR", length = 160)
    private String addrOfCar;

    @Column(name = "STATUS_OF_CAR", length = 16)
    private String statusOfCar;

    @Column(name = "TO_RECLAIM_CAR", length = 2)
    private String toReclaimCar;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "RECLAIM_CAR_DATE")
    private Date reclaimCarDate;

    @Column(name = "IS_FRAUD", length = 2)
    private String isFraud;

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

    public Date getCfvTime() {
        return cfvTime;
    }

    public void setCfvTime(Date cfvTime) {
        this.cfvTime = cfvTime;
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

    public String getCfvAddrType() {
        return cfvAddrType;
    }

    public void setCfvAddrType(String cfvAddrType) {
        this.cfvAddrType = cfvAddrType;
    }

    public String getAddrValid() {
        return addrValid;
    }

    public void setAddrValid(String addrValid) {
        this.addrValid = addrValid;
    }

    public String getMetCustomer() {
        return metCustomer;
    }

    public void setMetCustomer(String metCustomer) {
        this.metCustomer = metCustomer;
    }

    public String getSawCar() {
        return sawCar;
    }

    public void setSawCar(String sawCar) {
        this.sawCar = sawCar;
    }

    public String getAddrOfCar() {
        return addrOfCar;
    }

    public void setAddrOfCar(String addrOfCar) {
        this.addrOfCar = addrOfCar;
    }

    public String getStatusOfCar() {
        return statusOfCar;
    }

    public void setStatusOfCar(String statusOfCar) {
        this.statusOfCar = statusOfCar;
    }

    public String getToReclaimCar() {
        return toReclaimCar;
    }

    public void setToReclaimCar(String toReclaimCar) {
        this.toReclaimCar = toReclaimCar;
    }

    public Date getReclaimCarDate() {
        return reclaimCarDate;
    }

    public void setReclaimCarDate(Date reclaimCarDate) {
        this.reclaimCarDate = reclaimCarDate;
    }

    public String getIsFraud() {
        return isFraud;
    }

    public void setIsFraud(String isFraud) {
        this.isFraud = isFraud;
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
