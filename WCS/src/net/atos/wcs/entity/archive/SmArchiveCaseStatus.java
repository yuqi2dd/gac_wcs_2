package net.atos.wcs.entity.archive;

import java.util.Date;

/**
 * 归档状态表实体类
 * 对应表：SM_ARCHIVE_CASE_STATUS
 */
public class SmArchiveCaseStatus implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    // Fields
    private String caseId;                      // 案件ID（主键）
    private String contractId;                  // 合同ID
    private String contractNo;                  // 合同号
    private String lastArchiveRestoreFlag;      // 最后一次归档恢复标志(ARCHIVE/RESTORE)
    private Date archiveRestoreDate;            // 归档恢复日期
    private String archiveStatus;               // 归档状态(SUCCESS/FAIL/PARTIAL/RUNNING)
    private Date lastArchiveTime;               // 最后一次归档时间
    private String restoreStatus;               // 恢复状态(SUCCESS/FAIL/PARTIAL/RUNNING)
    private Date lastRestoreTime;               // 最后一次恢复时间
    private Date createTime;                    // 创建时间
    private Date updateTime;                    // 更新时间
    private String remark;                      // 备注
    private String restoreType;                 // 恢复类型(MANUAL-手工恢复/BATCH-批量恢复)

    // Constructors

    /**
     * default constructor
     */
    public SmArchiveCaseStatus() {
    }

    /**
     * constructor with required fields
     */
    public SmArchiveCaseStatus(String caseId, Date archiveRestoreDate) {
        this.caseId = caseId;
        this.archiveRestoreDate = archiveRestoreDate;
    }

    /**
     * full constructor
     */
    public SmArchiveCaseStatus(String caseId, String contractId, String contractNo,
                               String lastArchiveRestoreFlag, Date archiveRestoreDate, String archiveStatus,
                               Date lastArchiveTime, String restoreStatus, Date lastRestoreTime,
                               Date createTime, Date updateTime, String remark, String restoreType) {
        this.caseId = caseId;
        this.contractId = contractId;
        this.contractNo = contractNo;
        this.lastArchiveRestoreFlag = lastArchiveRestoreFlag;
        this.archiveRestoreDate = archiveRestoreDate;
        this.archiveStatus = archiveStatus;
        this.lastArchiveTime = lastArchiveTime;
        this.restoreStatus = restoreStatus;
        this.lastRestoreTime = lastRestoreTime;
        this.createTime = createTime;
        this.updateTime = updateTime;
        this.remark = remark;
        this.restoreType = restoreType;
    }

    // Property accessors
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

    public String getLastArchiveRestoreFlag() {
        return this.lastArchiveRestoreFlag;
    }

    public void setLastArchiveRestoreFlag(String lastArchiveRestoreFlag) {
        this.lastArchiveRestoreFlag = lastArchiveRestoreFlag;
    }

    public Date getArchiveRestoreDate() {
        return this.archiveRestoreDate;
    }

    public void setArchiveRestoreDate(Date archiveRestoreDate) {
        this.archiveRestoreDate = archiveRestoreDate;
    }

    public String getArchiveStatus() {
        return this.archiveStatus;
    }

    public void setArchiveStatus(String archiveStatus) {
        this.archiveStatus = archiveStatus;
    }

    public Date getLastArchiveTime() {
        return this.lastArchiveTime;
    }

    public void setLastArchiveTime(Date lastArchiveTime) {
        this.lastArchiveTime = lastArchiveTime;
    }

    public String getRestoreStatus() {
        return this.restoreStatus;
    }

    public void setRestoreStatus(String restoreStatus) {
        this.restoreStatus = restoreStatus;
    }

    public Date getLastRestoreTime() {
        return this.lastRestoreTime;
    }

    public void setLastRestoreTime(Date lastRestoreTime) {
        this.lastRestoreTime = lastRestoreTime;
    }

    public String getRestoreType() {
        return this.restoreType;
    }

    public void setRestoreType(String restoreType) {
        this.restoreType = restoreType;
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

}