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
@Table(name = "PM_CUST_FEE")
public class AgentCustFee {

    @Id
    @Column(name = "ID", length = 10)
    private String id;

    @Column(name = "FEE_AMT")
    private BigDecimal feeAmt;

    @Temporal(TemporalType.DATE)
    @Column(name = "FEE_DATE")
    private Date feeDate;

    @Column(name = "AGENT_CASE_ID", nullable = false)
    private Integer agentCase;

    @Column(name = "FEE_RATE_ID", nullable = false)
    private String feeRate;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public BigDecimal getFeeAmt() {
        return feeAmt;
    }

    public void setFeeAmt(BigDecimal feeAmt) {
        this.feeAmt = feeAmt;
    }

    public Date getFeeDate() {
        return feeDate;
    }

    public void setFeeDate(Date feeDate) {
        this.feeDate = feeDate;
    }

    public Integer getAgentCase() {
        return agentCase;
    }

    public void setAgentCase(Integer agentCase) {
        this.agentCase = agentCase;
    }

    public String getFeeRate() {
        return feeRate;
    }

    public void setFeeRate(String feeRate) {
        this.feeRate = feeRate;
    }
}
