package net.atos.wcs.entity.archive;

import java.util.Date;

/**
 * 归档统计表实体类
 * 对应表：SM_ARCHIVE_TABLE_LOG
 */
public class SmArchiveTableLog implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    // Fields
    private String id;                    // 主键ID
    private String tableName;             // 表名
    private String archiveRestoreFlag;    // 归档恢复标志(ARCHIVE/RESTORE)
    private Date archiveRestoreDate;      // 归档恢复日期
    private String status;                // 状态(SUCCESS/FAIL/RUNNING/PARTIAL)
    private String errorMsg;              // 错误信息
    private Date startTime;               // 开始时间
    private Date endTime;                 // 结束时间
    private String batchId;               // 批次ID
    private String remark;                // 备注

    // Constructors

    /** default constructor */
    public SmArchiveTableLog() {
    }

    /** constructor with required fields */
    public SmArchiveTableLog(String tableName, Date archiveRestoreDate) {
        this.tableName = tableName;
        this.archiveRestoreDate = archiveRestoreDate;
    }

    /** full constructor */
    public SmArchiveTableLog(String id, String tableName, String archiveRestoreFlag, 
                           Date archiveRestoreDate, String status, String errorMsg, 
                           Date startTime, Date endTime, String batchId, String remark) {
        this.id = id;
        this.tableName = tableName;
        this.archiveRestoreFlag = archiveRestoreFlag;
        this.archiveRestoreDate = archiveRestoreDate;
        this.status = status;
        this.errorMsg = errorMsg;
        this.startTime = startTime;
        this.endTime = endTime;
        this.batchId = batchId;
        this.remark = remark;
    }

    // Property accessors
    public String getId() {
        return this.id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTableName() {
        return this.tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public String getArchiveRestoreFlag() {
        return this.archiveRestoreFlag;
    }

    public void setArchiveRestoreFlag(String archiveRestoreFlag) {
        this.archiveRestoreFlag = archiveRestoreFlag;
    }

    public Date getArchiveRestoreDate() {
        return this.archiveRestoreDate;
    }

    public void setArchiveRestoreDate(Date archiveRestoreDate) {
        this.archiveRestoreDate = archiveRestoreDate;
    }

    public String getStatus() {
        return this.status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getErrorMsg() {
        return this.errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public String getBatchId() {
        return this.batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public String getRemark() {
        return this.remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    @Override
    public boolean equals(Object other) {
        if ((this == other)) return true;
        if ((other == null)) return false;
        if (!(other instanceof SmArchiveTableLog)) return false;
        SmArchiveTableLog castOther = (SmArchiveTableLog) other;

        return ((this.getId() == castOther.getId()) || 
                (this.getId() != null && castOther.getId() != null && 
                 this.getId().equals(castOther.getId())));
    }

    @Override
    public int hashCode() {
        int result = 17;
        result = 37 * result + 
                 (getId() == null ? 0 : this.getId().hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SmArchiveTableLog[id=" + id + 
               ", tableName=" + tableName + 
               ", archiveRestoreFlag=" + archiveRestoreFlag +
               ", archiveRestoreDate=" + archiveRestoreDate +
               ", status=" + status + 
               ", batchId=" + batchId + 
               ", remark=" + remark + "]";
    }
}