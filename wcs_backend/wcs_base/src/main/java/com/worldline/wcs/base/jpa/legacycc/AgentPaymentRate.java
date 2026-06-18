package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@IdClass(AgentPaymentRateId.class)
@Table(name = "PM_PAYMENT_RATE")
public class AgentPaymentRate {

    @Id
    @Column(name = "POSITION_ID", length = 10)
    private String agentId;

    @Id
    @Column(name = "BRANCH", length = 4)
    private String branch;

    @Id
    @Column(name = "HAND")
    private Integer hand;

    @Id
    @Column(name = "BATCH_ID", length = 10)
    private String batchId;

    @Id
    @Column(name = "RATE_MONTH", length = 6)
    private String month;

    @Column(name = "PAYMENT_RATE", precision = 8, scale = 4)
    private BigDecimal paymentRate;

    @Column(name = "PAYMENT", precision = 38, scale = 2)
    private BigDecimal payment;

    @Column(name = "PENDING_AMT", precision = 38, scale = 2)
    private BigDecimal pendingAmt;

    public String getAgentId() {
        return agentId;
    }

    public void setAgentId(String agentId) {
        this.agentId = agentId;
    }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public Integer getHand() {
        return hand;
    }

    public void setHand(Integer hand) {
        this.hand = hand;
    }

    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public BigDecimal getPaymentRate() {
        return paymentRate;
    }

    public void setPaymentRate(BigDecimal paymentRate) {
        this.paymentRate = paymentRate;
    }

    public BigDecimal getPayment() {
        return payment;
    }

    public void setPayment(BigDecimal payment) {
        this.payment = payment;
    }

    public BigDecimal getPendingAmt() {
        return pendingAmt;
    }

    public void setPendingAmt(BigDecimal pendingAmt) {
        this.pendingAmt = pendingAmt;
    }
}
