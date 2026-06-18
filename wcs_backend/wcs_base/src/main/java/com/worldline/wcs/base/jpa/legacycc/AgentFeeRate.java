package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@IdClass(AgentFeeRateId.class)
@Table(name = "PM_AGENT_FEE_RATE")
public class AgentFeeRate {

    @Id
    @Column(name = "AGENT_ID", length = 10)
    private String agentId;

    @Id
    @Column(name = "BRANCH", length = 4)
    private String branch;

    @Id
    @Column(name = "HAND")
    private Integer hand;

    @Column(name = "FEE_RATE", precision = 8, scale = 4)
    private BigDecimal feeRate;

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

    public BigDecimal getFeeRate() {
        return feeRate;
    }

    public void setFeeRate(BigDecimal feeRate) {
        this.feeRate = feeRate;
    }
}
