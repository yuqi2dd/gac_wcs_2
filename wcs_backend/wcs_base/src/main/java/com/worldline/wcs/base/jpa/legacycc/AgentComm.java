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
@Table(name = "PM_AGENT_COMM")
public class AgentComm {

    @Id
    @Column(name = "FEE_SEQ")
    private Integer feeSeq;

    @Temporal(TemporalType.DATE)
    @Column(name = "CALC_TIME", nullable = false)
    private Date calcTime;

    @Column(name = "CURRENCY", nullable = false, length = 3)
    private String currency;

    @Column(name = "COMMISION", precision = 15)
    private BigDecimal commision;

    @Column(name = "AGENT_ID", nullable = false, length = 10)
    private String agent;

    public Integer getFeeSeq() {
        return feeSeq;
    }

    public void setFeeSeq(Integer feeSeq) {
        this.feeSeq = feeSeq;
    }

    public Date getCalcTime() {
        return calcTime;
    }

    public void setCalcTime(Date calcTime) {
        this.calcTime = calcTime;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public BigDecimal getCommision() {
        return commision;
    }

    public void setCommision(BigDecimal commision) {
        this.commision = commision;
    }

    public String getAgent() {
        return agent;
    }

    public void setAgent(String agent) {
        this.agent = agent;
    }
}
