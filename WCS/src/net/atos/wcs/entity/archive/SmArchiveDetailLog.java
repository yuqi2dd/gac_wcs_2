package net.atos.wcs.entity.archive;

import java.util.Date;

/**
 * 归档明细日志表实体类
 * SM_ARCHIVE_DETAIL_LOG
 * 
 * @author Auto Generated
 */
public class SmArchiveDetailLog implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    // Fields
    private String detailId;            // 自增ID
    private String tableName;           // 表名
    private String caseId;              // 案件ID
    private String contractId;          // 合同ID
    private String contractNo;          // 合同号
    private Date archiveDate;           // 归档日期
    private String entryId;             // 记录ID
    private String successArchiveLine;  // 成功归档行标识
    private String errorArchiveLine;    // 失败归档行标识
    private String status;              // 状态(SUCCESS/FAIL)
    private String failReason;          // 失败原因
    private Date operateTime;           // 操作时间
    private String batchId;             // 批次ID
    private String archiveTableLogId;   // 关联的表级日志ID
    private String remark;              // 备注

    // Constructors
    /** default constructor */
    public SmArchiveDetailLog() {
    }

    /** constructor with required fields */
    public SmArchiveDetailLog(String tableName, Date archiveDate) {
        this.tableName = tableName;
        this.archiveDate = archiveDate;
    }

    // Property accessors
    public String getDetailId() {
        return this.detailId;
    }

    public void setDetailId(String detailId) {
        this.detailId = detailId;
    }

    public String getTableName() {
        return this.tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public String getCaseId() {
        return this.caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getContractId() {
        return this.contractId;
    }

    public void setContractId(String contractId) {
        this.contractId = contractId;
    }

    public String getContractNo() {
        return this.contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public Date getArchiveDate() {
        return this.archiveDate;
    }

    public void setArchiveDate(Date archiveDate) {
        this.archiveDate = archiveDate;
    }

    public String getEntryId() {
        return this.entryId;
    }

    public void setEntryId(String entryId) {
        this.entryId = entryId;
    }

    public String getSuccessArchiveLine() {
        return this.successArchiveLine;
    }

    public void setSuccessArchiveLine(String successArchiveLine) {
        this.successArchiveLine = successArchiveLine;
    }

    public String getErrorArchiveLine() {
        return this.errorArchiveLine;
    }

    public void setErrorArchiveLine(String errorArchiveLine) {
        this.errorArchiveLine = errorArchiveLine;
    }

    public String getStatus() {
        return this.status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getFailReason() {
        return this.failReason;
    }

    public void setFailReason(String failReason) {
        this.failReason = failReason;
    }

    public Date getOperateTime() {
        return this.operateTime;
    }

    public void setOperateTime(Date operateTime) {
        this.operateTime = operateTime;
    }

    public String getBatchId() {
        return this.batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public String getArchiveTableLogId() {
        return this.archiveTableLogId;
    }

    public void setArchiveTableLogId(String archiveTableLogId) {
        this.archiveTableLogId = archiveTableLogId;
    }

    public String getRemark() {
        return this.remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
