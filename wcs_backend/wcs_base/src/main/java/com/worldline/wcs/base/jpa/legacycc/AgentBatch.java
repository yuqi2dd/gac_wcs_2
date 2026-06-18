package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "PM_AGENT_BATCH")
public class AgentBatch {

    @Id
    @Column(name = "BATCH_ID", length = 10)
    private String batchId;

    @Column(name = "BATCH_NUMBER", nullable = false)
    private Integer batchNumber;

    @Column(name = "EXPORT_STATUS", nullable = false, length = 10)
    private String exportStatus;

    @Temporal(TemporalType.DATE)
    @Column(name = "EXPORT_TIME")
    private Date exportTime;

    @Column(name = "FILEDELFLAG", length = 1)
    private String fileDelFlag;

    @Column(name = "BANK", length = 4)
    private String bank;

    @Column(name = "HAND3")
    private Integer hand3;

    @Column(name = "BATCH_CREATE_ID")
    private Integer batchCreateId;

    @Column(name = "AGENT_ID", nullable = false, length = 10)
    private String agent;

    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public Integer getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(Integer batchNumber) {
        this.batchNumber = batchNumber;
    }

    public String getExportStatus() {
        return exportStatus;
    }

    public void setExportStatus(String exportStatus) {
        this.exportStatus = exportStatus;
    }

    public Date getExportTime() {
        return exportTime;
    }

    public void setExportTime(Date exportTime) {
        this.exportTime = exportTime;
    }

    public String getFileDelFlag() {
        return fileDelFlag;
    }

    public void setFileDelFlag(String fileDelFlag) {
        this.fileDelFlag = fileDelFlag;
    }

    public String getBank() {
        return bank;
    }

    public void setBank(String bank) {
        this.bank = bank;
    }

    public Integer getHand3() {
        return hand3;
    }

    public void setHand3(Integer hand3) {
        this.hand3 = hand3;
    }

    public Integer getBatchCreateId() {
        return batchCreateId;
    }

    public void setBatchCreateId(Integer batchCreateId) {
        this.batchCreateId = batchCreateId;
    }

    public String getAgent() {
        return agent;
    }

    public void setAgent(String agent) {
        this.agent = agent;
    }
}
