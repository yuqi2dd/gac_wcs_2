package com.worldline.wcs.web.bizparameters.agentrate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "PM_AGENT_RATE")
public class AgentRate {

    @Id
    @Column(name = "AGENT_ID", nullable = false, length = 10)
    private String agentId;

    @Column(name = "RATE_FIRST", nullable = false, precision = 5)
    private BigDecimal rateFirst;

    @Column(name = "RATE_SECOND", nullable = false, precision = 5)
    private BigDecimal rateSecond;

    @Column(name = "RATE_THIRD", nullable = false, precision = 5)
    private BigDecimal rateThird;

    @Column(name = "RATE_FOUR", nullable = false, precision = 5)
    private BigDecimal rateFour;

    @Column(name = "RATE_FIVE", nullable = false, precision = 5)
    private BigDecimal rateFive;

    @Column(name = "RATE_SIX", nullable = false, precision = 5)
    private BigDecimal rateSix;

    @Column(name = "RATE_SEVEN", nullable = false, precision = 5)
    private BigDecimal rateSeven;

    @Column(name = "RATE_EIGHT", nullable = false, precision = 5)
    private BigDecimal rateEight;

    public String getAgentId() {
        return agentId;
    }

    public void setAgentId(String agentId) {
        this.agentId = agentId;
    }

    public BigDecimal getRateFirst() {
        return rateFirst;
    }

    public void setRateFirst(BigDecimal rateFirst) {
        this.rateFirst = rateFirst;
    }

    public BigDecimal getRateSecond() {
        return rateSecond;
    }

    public void setRateSecond(BigDecimal rateSecond) {
        this.rateSecond = rateSecond;
    }

    public BigDecimal getRateThird() {
        return rateThird;
    }

    public void setRateThird(BigDecimal rateThird) {
        this.rateThird = rateThird;
    }

    public BigDecimal getRateFour() {
        return rateFour;
    }

    public void setRateFour(BigDecimal rateFour) {
        this.rateFour = rateFour;
    }

    public BigDecimal getRateFive() {
        return rateFive;
    }

    public void setRateFive(BigDecimal rateFive) {
        this.rateFive = rateFive;
    }

    public BigDecimal getRateSix() {
        return rateSix;
    }

    public void setRateSix(BigDecimal rateSix) {
        this.rateSix = rateSix;
    }

    public BigDecimal getRateSeven() {
        return rateSeven;
    }

    public void setRateSeven(BigDecimal rateSeven) {
        this.rateSeven = rateSeven;
    }

    public BigDecimal getRateEight() {
        return rateEight;
    }

    public void setRateEight(BigDecimal rateEight) {
        this.rateEight = rateEight;
    }
}
