package com.worldline.wcs.base.jpa.batchwriteoff;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "bd_batch_writeoff_apply")
public class BatchWriteoffApply {

    @Id
    @Column(name = "id", length = 32)
    private String Id;

    @Column(name = "case_id", length = 20)
    private String caseId;

    @Column(name = "contract_No", length = 20)
    private String contractNo;

    @Column(name = "remark", length = 1000)
    private String remark;

    @Column(name = "nca_Writeoff_Flag", length = 1)
    private String ncaWriteoffFlag;

    @Column(name = "writeOff_Reason", length = 100)
    private String writeOffReason;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "update_Time")
    private Date updateTime;

    @Column(name = "update_User", length = 20)
    private String updateUser;

    @Column(name = "apply_Status", length = 1)
    private String applyStatus;

    @Column(name = "insert_batch", length = 50)
    private String insertBatch;

    public String getId() {
        return Id;
    }

    public void setId(String Id) {
        this.Id = Id;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getNcaWriteoffFlag() {
        return ncaWriteoffFlag;
    }

    public void setNcaWriteoffFlag(String ncaWriteoffFlag) {
        this.ncaWriteoffFlag = ncaWriteoffFlag;
    }

    public String getWriteOffReason() {
        return writeOffReason;
    }

    public void setWriteOffReason(String writeOffReason) {
        this.writeOffReason = writeOffReason;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public String getUpdateUser() {
        return updateUser;
    }

    public void setUpdateUser(String updateUser) {
        this.updateUser = updateUser;
    }

    public String getApplyStatus() {
        return applyStatus;
    }

    public void setApplyStatus(String applyStatus) {
        this.applyStatus = applyStatus;
    }

    public String getInsertBatch() {
        return insertBatch;
    }

    public void setInsertBatch(String insertBatch) {
        this.insertBatch = insertBatch;
    }
}
