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
@Table(name = "CM_INSTALLMENT_ACTION")
public class InstallmentAction {

    @Id
    @Column(name = "ACTION_ID", length = 20)
    private String actionId;

    @Column(name = "INSTALLMENT_TIMES")
    private Integer installmentTimes;

    @Column(name = "INSTALLMENT_AMOUNT", precision = 15)
    private BigDecimal installmentAmount;

    @Temporal(TemporalType.DATE)
    @Column(name = "INSTALLMENT_CHECK_DATE")
    private Date installmentCheckDate;

    @Column(name = "INTERVAL_TIME")
    private Integer intervalTime;

    @Column(name = "LAST_INSTALL_AMOUNT", precision = 15)
    private BigDecimal lastInstallAmount;

    @Column(name = "FIRST_INSTALL_PAYMENT", precision = 15)
    private BigDecimal firstInstallPayment;

    @Column(name = "CURRENT_INSTALL_AMT", precision = 15)
    private BigDecimal currentInstallAmt;

    @Column(name = "CURRENT_INDEX")
    private Integer currentIndex;

    @Column(name = "CURRENT_ACTION_ID", length = 20)
    private String currentActionId;

    public String getActionId() {
        return actionId;
    }

    public void setActionId(String actionId) {
        this.actionId = actionId;
    }

    public Integer getInstallmentTimes() {
        return installmentTimes;
    }

    public void setInstallmentTimes(Integer installmentTimes) {
        this.installmentTimes = installmentTimes;
    }

    public BigDecimal getInstallmentAmount() {
        return installmentAmount;
    }

    public void setInstallmentAmount(BigDecimal installmentAmount) {
        this.installmentAmount = installmentAmount;
    }

    public Date getInstallmentCheckDate() {
        return installmentCheckDate;
    }

    public void setInstallmentCheckDate(Date installmentCheckDate) {
        this.installmentCheckDate = installmentCheckDate;
    }

    public Integer getIntervalTime() {
        return intervalTime;
    }

    public void setIntervalTime(Integer intervalTime) {
        this.intervalTime = intervalTime;
    }

    public BigDecimal getLastInstallAmount() {
        return lastInstallAmount;
    }

    public void setLastInstallAmount(BigDecimal lastInstallAmount) {
        this.lastInstallAmount = lastInstallAmount;
    }

    public BigDecimal getFirstInstallPayment() {
        return firstInstallPayment;
    }

    public void setFirstInstallPayment(BigDecimal firstInstallPayment) {
        this.firstInstallPayment = firstInstallPayment;
    }

    public BigDecimal getCurrentInstallAmt() {
        return currentInstallAmt;
    }

    public void setCurrentInstallAmt(BigDecimal currentInstallAmt) {
        this.currentInstallAmt = currentInstallAmt;
    }

    public Integer getCurrentIndex() {
        return currentIndex;
    }

    public void setCurrentIndex(Integer currentIndex) {
        this.currentIndex = currentIndex;
    }

    public String getCurrentActionId() {
        return currentActionId;
    }

    public void setCurrentActionId(String currentActionId) {
        this.currentActionId = currentActionId;
    }
}
