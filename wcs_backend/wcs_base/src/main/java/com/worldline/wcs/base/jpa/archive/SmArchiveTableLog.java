package com.worldline.wcs.base.jpa.archive;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "SM_ARCHIVE_TABLE_LOG")
public class SmArchiveTableLog {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "TABLE_NAME", nullable = false, length = 100)
    private String tableName;

    @Column(name = "ARCHIVE_RESTORE_FLAG", length = 10)
    private String archiveRestoreFlag;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ARCHIVE_RESTORE_DATE", nullable = false)
    private Date archiveRestoreDate;

    @Column(name = "STATUS", length = 20)
    private String status;

    @Column(name = "ERROR_MSG", length = 4000)
    private String errorMsg;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "START_TIME")
    private Date startTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "END_TIME")
    private Date endTime;

    @Column(name = "BATCH_ID", length = 50)
    private String batchId;

    @Column(name = "REMARK", length = 500)
    private String remark;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
