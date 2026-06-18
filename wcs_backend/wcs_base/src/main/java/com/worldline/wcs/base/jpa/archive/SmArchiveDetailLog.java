package com.worldline.wcs.base.jpa.archive;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "SM_ARCHIVE_DETAIL_LOG")
public class SmArchiveDetailLog {

    @Id
    @Column(name = "DETAIL_ID", length = 32)
    private String detailId;

    @Column(name = "TABLE_NAME", nullable = false, length = 100)
    private String tableName;

    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Column(name = "CONTRACT_ID", length = 20)
    private String contractId;

    @Column(name = "CONTRACT_NO", length = 50)
    private String contractNo;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ARCHIVE_DATE", nullable = false)
    private Date archiveDate;

    @Column(name = "ENTRY_ID", length = 32)
    private String entryId;

    @Column(name = "SUCCESS_ARCHIVE_LINE", length = 1)
    private String successArchiveLine;

    @Column(name = "ERROR_ARCHIVE_LINE", length = 1)
    private String errorArchiveLine;

    @Column(name = "STATUS", length = 20)
    private String status;

    @Column(name = "FAIL_REASON", length = 4000)
    private String failReason;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "OPERATE_TIME")
    private Date operateTime;

    @Column(name = "BATCH_ID", length = 50)
    private String batchId;

    @Column(name = "ARCHIVE_TABLE_LOG_ID", length = 32)
    private String archiveTableLogId;

    @Column(name = "REMARK", length = 500)
    private String remark;

    public String getDetailId() {
        return detailId;
    }

    public void setDetailId(String detailId) {
        this.detailId = detailId;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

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

    public Date getArchiveDate() {
        return archiveDate;
    }

    public void setArchiveDate(Date archiveDate) {
        this.archiveDate = archiveDate;
    }

    public String getEntryId() {
        return entryId;
    }

    public void setEntryId(String entryId) {
        this.entryId = entryId;
    }

    public String getSuccessArchiveLine() {
        return successArchiveLine;
    }

    public void setSuccessArchiveLine(String successArchiveLine) {
        this.successArchiveLine = successArchiveLine;
    }

    public String getErrorArchiveLine() {
        return errorArchiveLine;
    }

    public void setErrorArchiveLine(String errorArchiveLine) {
        this.errorArchiveLine = errorArchiveLine;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getFailReason() {
        return failReason;
    }

    public void setFailReason(String failReason) {
        this.failReason = failReason;
    }

    public Date getOperateTime() {
        return operateTime;
    }

    public void setOperateTime(Date operateTime) {
        this.operateTime = operateTime;
    }

    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public String getArchiveTableLogId() {
        return archiveTableLogId;
    }

    public void setArchiveTableLogId(String archiveTableLogId) {
        this.archiveTableLogId = archiveTableLogId;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
