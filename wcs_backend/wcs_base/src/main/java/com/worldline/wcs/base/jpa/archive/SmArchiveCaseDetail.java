package com.worldline.wcs.base.jpa.archive;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "SM_ARCHIVE_CASE_DETAIL")
public class SmArchiveCaseDetail {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseId;

    @Column(name = "CONTRACT_ID", length = 20)
    private String contractId;

    @Column(name = "CONTRACT_NO", length = 50)
    private String contractNo;

    @Column(name = "ARCHIVE_RESTORE_FLAG", length = 10)
    private String archiveRestoreFlag;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ARCHIVE_RESTORE_DATE", nullable = false)
    private Date archiveRestoreDate;

    @Column(name = "TABLE_NAME", length = 20)
    private String tableName;

    @Column(name = "DATABASE_NAME", length = 20)
    private String databaseName;

    @Column(name = "RESTORE_TYPE", length = 20)
    private String restoreType;

    @Column(name = "ARCHIVE_RESTORE_RECORD_COUNT")
    private Integer archiveRestoreRecordCount;

    @Column(name = "STATUS", length = 10)
    private String status;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_TIME")
    private Date createTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATE_TIME")
    private Date updateTime;

    @Column(name = "REMARK", length = 500)
    private String remark;

    @Column(name = "BATCH_ID", length = 32)
    private String batchId;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getArchiveRestoreFlag() {
        return archiveRestoreFlag;
    }

    public void setArchiveRestoreFlag(String archiveRestoreFlag) {
        this.archiveRestoreFlag = archiveRestoreFlag;
    }

    public Date getArchiveRestoreDate() {
        return archiveRestoreDate;
    }

    public void setArchiveRestoreDate(Date archiveRestoreDate) {
        this.archiveRestoreDate = archiveRestoreDate;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public String getDatabaseName() {
        return databaseName;
    }

    public void setDatabaseName(String databaseName) {
        this.databaseName = databaseName;
    }

    public String getRestoreType() {
        return restoreType;
    }

    public void setRestoreType(String restoreType) {
        this.restoreType = restoreType;
    }

    public Integer getArchiveRestoreRecordCount() {
        return archiveRestoreRecordCount;
    }

    public void setArchiveRestoreRecordCount(Integer archiveRestoreRecordCount) {
        this.archiveRestoreRecordCount = archiveRestoreRecordCount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }
}
