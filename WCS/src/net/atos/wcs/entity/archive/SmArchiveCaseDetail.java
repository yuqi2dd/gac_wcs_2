package net.atos.wcs.entity.archive;

import java.util.Date;

/**
 * 案件归档明细表实体类
 * 对应表：SM_ARCHIVE_CASE_DETAIL
 */
public class SmArchiveCaseDetail implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    // Fields
    private String id;                    // 主键ID
    private String caseId;                // 案件ID
    private String contractId;            // 合同ID
    private String contractNo;            // 合同号
    private String archiveRestoreFlag;    // 归档恢复标志(ARCHIVE/RESTORE)
    private Date archiveRestoreDate;      // 归档恢复日期
    private String tableName;             // 表名
    private String databaseName;          // 数据库名
    private String restoreType;           // 恢复类型
    private Integer archiveRestoreRecordCount; // 归档恢复记录数量
    private String status;                // 操作状态(SUCCESS/FAILED)
    private Date createTime;              // 创建时间
    private Date updateTime;              // 更新时间
    private String remark;                // 备注
    private String batchId;               // 批次ID

    // Constructors

    /** default constructor */
    public SmArchiveCaseDetail() {
    }

    /** constructor with required fields */
    public SmArchiveCaseDetail(String caseId, Date archiveRestoreDate) {
        this.caseId = caseId;
        this.archiveRestoreDate = archiveRestoreDate;
    }

    /** full constructor */
    public SmArchiveCaseDetail(String id, String caseId, String contractId, String contractNo,
                             String archiveRestoreFlag, Date archiveRestoreDate, String tableName,
                             String databaseName, String restoreType, Integer archiveRestoreRecordCount,
                             String status, Date createTime, Date updateTime, String remark, String batchId) {
        this.id = id;
        this.caseId = caseId;
        this.contractId = contractId;
        this.contractNo = contractNo;
        this.archiveRestoreFlag = archiveRestoreFlag;
        this.archiveRestoreDate = archiveRestoreDate;
        this.tableName = tableName;
        this.databaseName = databaseName;
        this.restoreType = restoreType;
        this.archiveRestoreRecordCount = archiveRestoreRecordCount;
        this.status = status;
        this.createTime = createTime;
        this.updateTime = updateTime;
        this.remark = remark;
        this.batchId = batchId;
    }

    // Property accessors
    public String getId() {
        return this.id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getTableName() {
        return this.tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public String getDatabaseName() {
        return this.databaseName;
    }

    public void setDatabaseName(String databaseName) {
        this.databaseName = databaseName;
    }

    public String getRestoreType() {
        return this.restoreType;
    }

    public void setRestoreType(String restoreType) {
        this.restoreType = restoreType;
    }

    public Integer getArchiveRestoreRecordCount() {
        return this.archiveRestoreRecordCount;
    }

    public void setArchiveRestoreRecordCount(Integer archiveRestoreRecordCount) {
        this.archiveRestoreRecordCount = archiveRestoreRecordCount;
    }

    public String getStatus() {
        return this.status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public String getRemark() {
        return this.remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getBatchId() {
        return this.batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    @Override
    public boolean equals(Object other) {
        if ((this == other)) return true;
        if ((other == null)) return false;
        if (!(other instanceof SmArchiveCaseDetail)) return false;
        SmArchiveCaseDetail castOther = (SmArchiveCaseDetail) other;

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
        return "SmArchiveCaseDetail[id=" + id + 
               ", caseId=" + caseId + 
               ", contractId=" + contractId +
               ", contractNo=" + contractNo +
               ", tableName=" + tableName +
               ", archiveRestoreFlag=" + archiveRestoreFlag + "]";
    }
}
