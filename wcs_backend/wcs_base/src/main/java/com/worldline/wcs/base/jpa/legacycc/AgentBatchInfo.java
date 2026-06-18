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
@Table(name = "PM_AGENT_BATCH_INFO")
public class AgentBatchInfo {

    @Id
    @Column(name = "BATCH_ID", length = 10)
    private String batchId;

    @Column(name = "BATCH_CREATEMONTH", nullable = false, length = 7)
    private String batchCreateMonth;

    @Temporal(TemporalType.DATE)
    @Column(name = "BATCH_CREATEDATE", nullable = false)
    private Date batchCreateDate;

    @Column(name = "BANK", nullable = false, length = 4)
    private String bank;

    @Column(name = "AGENT_CODE", nullable = false, length = 10)
    private String agentCode;

    @Column(name = "BATCH_NUMBER", nullable = false)
    private Integer batchNumber;

    @Column(name = "HAND", nullable = false)
    private Integer hand;

    @Column(name = "PLAC_AMT", nullable = false, precision = 15)
    private BigDecimal placAmt;

    @Column(name = "PLAC_NUM", nullable = false)
    private Integer placNum;

    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public String getBatchCreateMonth() {
        return batchCreateMonth;
    }

    public void setBatchCreateMonth(String batchCreateMonth) {
        this.batchCreateMonth = batchCreateMonth;
    }

    public Date getBatchCreateDate() {
        return batchCreateDate;
    }

    public void setBatchCreateDate(Date batchCreateDate) {
        this.batchCreateDate = batchCreateDate;
    }

    public String getBank() {
        return bank;
    }

    public void setBank(String bank) {
        this.bank = bank;
    }

    public String getAgentCode() {
        return agentCode;
    }

    public void setAgentCode(String agentCode) {
        this.agentCode = agentCode;
    }

    public Integer getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(Integer batchNumber) {
        this.batchNumber = batchNumber;
    }

    public Integer getHand() {
        return hand;
    }

    public void setHand(Integer hand) {
        this.hand = hand;
    }

    public BigDecimal getPlacAmt() {
        return placAmt;
    }

    public void setPlacAmt(BigDecimal placAmt) {
        this.placAmt = placAmt;
    }

    public Integer getPlacNum() {
        return placNum;
    }

    public void setPlacNum(Integer placNum) {
        this.placNum = placNum;
    }
}
