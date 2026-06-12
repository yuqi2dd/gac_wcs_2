package net.atos.wcs.entity.archive;

import java.util.Date;

/**
 * 恢复案件临时表实体类
 * 对应表：SM_ARCHIVE_RESTORE_CASE_TEMP
 * 专门用于WCS数据库恢复功能，存储待恢复的案件清单
 */
public class SmArchiveRestoreCaseTemp implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    // Fields
    private String caseId;                // 案件ID
    private String contractNo;            // 合同号
    private String contractId;            // 合同ID
    private Date createTime;              // 创建时间

    // Constructors

    /** default constructor */
    public SmArchiveRestoreCaseTemp() {
    }

    /** constructor with required fields */
    public SmArchiveRestoreCaseTemp(String caseId) {
        this.caseId = caseId;
    }

    /** full constructor */
    public SmArchiveRestoreCaseTemp(String caseId, String contractNo, String contractId, Date createTime) {
        this.caseId = caseId;
        this.contractNo = contractNo;
        this.contractId = contractId;
        this.createTime = createTime;
    }

    // Property accessors
    public String getCaseId() {
        return this.caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getContractNo() {
        return this.contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public String getContractId() {
        return this.contractId;
    }

    public void setContractId(String contractId) {
        this.contractId = contractId;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    @Override
    public boolean equals(Object other) {
        if ((this == other)) return true;
        if ((other == null)) return false;
        if (!(other instanceof SmArchiveRestoreCaseTemp)) return false;
        SmArchiveRestoreCaseTemp castOther = (SmArchiveRestoreCaseTemp) other;

        return ((this.getCaseId() == castOther.getCaseId()) || 
                (this.getCaseId() != null && castOther.getCaseId() != null && 
                 this.getCaseId().equals(castOther.getCaseId())));
    }

    @Override
    public int hashCode() {
        int result = 17;
        result = 37 * result + 
                 (getCaseId() == null ? 0 : this.getCaseId().hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SmArchiveRestoreCaseTemp[caseId=" + caseId + 
               ", contractNo=" + contractNo + 
               ", contractId=" + contractId + 
               ", createTime=" + createTime + "]";
    }
}