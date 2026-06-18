package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "CM_ACTION_HXCZ")
public class ActionHxcz {

    @Id
    @Column(name = "ACTION_ID", length = 20)
    private String actionId;

    @Column(name = "PRINCIPLE", precision = 15)
    private BigDecimal principle;

    @Column(name = "INTEREST", precision = 15)
    private BigDecimal interest;

    @Column(name = "OVERDUE", precision = 15)
    private BigDecimal overdue;

    @Column(name = "HX_INTEREST", precision = 15)
    private BigDecimal hxInterest;

    public String getActionId() {
        return actionId;
    }

    public void setActionId(String actionId) {
        this.actionId = actionId;
    }

    public BigDecimal getPrinciple() {
        return principle;
    }

    public void setPrinciple(BigDecimal principle) {
        this.principle = principle;
    }

    public BigDecimal getInterest() {
        return interest;
    }

    public void setInterest(BigDecimal interest) {
        this.interest = interest;
    }

    public BigDecimal getOverdue() {
        return overdue;
    }

    public void setOverdue(BigDecimal overdue) {
        this.overdue = overdue;
    }

    public BigDecimal getHxInterest() {
        return hxInterest;
    }

    public void setHxInterest(BigDecimal hxInterest) {
        this.hxInterest = hxInterest;
    }
}
