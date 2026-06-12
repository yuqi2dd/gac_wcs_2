package net.atos.wcs.entity.archive;

import java.io.Serializable;
import java.util.Date;

/**
 * 归档案件临时表实体类
 * 对应表：SM_ARCHIVE_CASE_TEMP
 */
public class SmArchiveCaseTemp implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String caseId;          // 案件ID
    private String contractNo;      // 合同号
    private String contractId;      // 合同ID
    private Date createTime;        // 创建时间
    
    public SmArchiveCaseTemp() {
    }
    
    public SmArchiveCaseTemp(String caseId, String contractNo, String contractId) {
        this.caseId = caseId;
        this.contractNo = contractNo;
        this.contractId = contractId;
        this.createTime = new Date();
    }
    
    // Getters and Setters
    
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
    
    public String getContractId() {
        return contractId;
    }
    
    public void setContractId(String contractId) {
        this.contractId = contractId;
    }
    
    public Date getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
    
    @Override
    public String toString() {
        return "SmArchiveCaseTemp[" +
               "caseId='" + caseId + '\'' +
               ", contractNo='" + contractNo + '\'' +
               ", contractId='" + contractId + '\'' +
               ", createTime=" + createTime +
               ']';
    }
}
