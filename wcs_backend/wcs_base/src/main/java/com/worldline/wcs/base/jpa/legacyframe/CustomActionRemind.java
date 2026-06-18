package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "CM_CUSTOM_ACTION_REMIND")
public class CustomActionRemind {

    @Id
    @Column(name = "ACTION_ID", length = 20)
    private String actionId;

    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Column(name = "TASK_ID", length = 20)
    private String taskId;

    @Column(name = "TYPE", length = 3)
    private String type;

    @Column(name = "ACCTNBR", length = 19)
    private String acctnbr;

    @Column(name = "ACCTBANK", length = 4)
    private String acctbank;

    @Column(name = "COMMIT_AMOUNT", precision = 18, scale = 5)
    private BigDecimal commitAmount;

    @Column(name = "PAYMENT_AMOUNT", precision = 18, scale = 5)
    private BigDecimal paymentAmount;

    @Temporal(TemporalType.DATE)
    @Column(name = "COMMIT_DATE")
    private Date commitDate;

    @Column(name = "RESULT", length = 3)
    private String result;

    @Temporal(TemporalType.DATE)
    @Column(name = "RESULT_DATE")
    private Date resultDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "RESULT_TIME")
    private Date resultTime;

    public String getActionId() {
        return actionId;
    }

    public void setActionId(String actionId) {
        this.actionId = actionId;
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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getAcctnbr() {
        return acctnbr;
    }

    public void setAcctnbr(String acctnbr) {
        this.acctnbr = acctnbr;
    }

    public String getAcctbank() {
        return acctbank;
    }

    public void setAcctbank(String acctbank) {
        this.acctbank = acctbank;
    }

    public BigDecimal getCommitAmount() {
        return commitAmount;
    }

    public void setCommitAmount(BigDecimal commitAmount) {
        this.commitAmount = commitAmount;
    }

    public BigDecimal getPaymentAmount() {
        return paymentAmount;
    }

    public void setPaymentAmount(BigDecimal paymentAmount) {
        this.paymentAmount = paymentAmount;
    }

    public Date getCommitDate() {
        return commitDate;
    }

    public void setCommitDate(Date commitDate) {
        this.commitDate = commitDate;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public Date getResultDate() {
        return resultDate;
    }

    public void setResultDate(Date resultDate) {
        this.resultDate = resultDate;
    }

    public Date getResultTime() {
        return resultTime;
    }

    public void setResultTime(Date resultTime) {
        this.resultTime = resultTime;
    }
}
