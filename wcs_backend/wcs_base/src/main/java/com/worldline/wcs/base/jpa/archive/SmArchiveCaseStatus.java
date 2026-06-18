package com.worldline.wcs.base.jpa.archive;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "SM_ARCHIVE_CASE_STATUS")
public class SmArchiveCaseStatus {

    @Id
    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Column(name = "CONTRACT_ID", length = 20)
    private String contractId;

    @Column(name = "CONTRACT_NO", length = 50)
    private String contractNo;

    @Column(name = "LAST_ARCHIVE_RESTORE_FLAG", length = 10)
    private String lastArchiveRestoreFlag;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ARCHIVE_RESTORE_DATE", nullable = false)
    private Date archiveRestoreDate;

    @Column(name = "ARCHIVE_STATUS", length = 20)
    private String archiveStatus;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "LAST_ARCHIVE_TIME")
    private Date lastArchiveTime;

    @Column(name = "RESTORE_STATUS", length = 20)
    private String restoreStatus;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "LAST_RESTORE_TIME")
    private Date lastRestoreTime;

    @Column(name = "RESTORE_TYPE", length = 20)
    private String restoreType;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_TIME")
    private Date createTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATE_TIME")
    private Date updateTime;

    @Column(name = "REMARK", length = 500)
    private String remark;

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getContractId() {
        return contractId;
    }

    public void setContractId(String contractId) {
        this.contractId = contractId;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public String getLastArchiveRestoreFlag() {
        return lastArchiveRestoreFlag;
    }

    public void setLastArchiveRestoreFlag(String lastArchiveRestoreFlag) {
        this.lastArchiveRestoreFlag = lastArchiveRestoreFlag;
    }

    public Date getArchiveRestoreDate() {
        return archiveRestoreDate;
    }

    public void setArchiveRestoreDate(Date archiveRestoreDate) {
        this.archiveRestoreDate = archiveRestoreDate;
    }

    public String getArchiveStatus() {
        return archiveStatus;
    }

    public void setArchiveStatus(String archiveStatus) {
        this.archiveStatus = archiveStatus;
    }

    public Date getLastArchiveTime() {
        return lastArchiveTime;
    }

    public void setLastArchiveTime(Date lastArchiveTime) {
        this.lastArchiveTime = lastArchiveTime;
    }

    public String getRestoreStatus() {
        return restoreStatus;
    }

    public void setRestoreStatus(String restoreStatus) {
        this.restoreStatus = restoreStatus;
    }

    public Date getLastRestoreTime() {
        return lastRestoreTime;
    }

    public void setLastRestoreTime(Date lastRestoreTime) {
        this.lastRestoreTime = lastRestoreTime;
    }

    public String getRestoreType() {
        return restoreType;
    }

    public void setRestoreType(String restoreType) {
        this.restoreType = restoreType;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
