package com.worldline.wcs.base.jpa.inforepairdata;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "ct_info_repair_feedback")
public class InfoRepairFeedback {

    @Id
    @Column(name = "id", length = 32)
    private String Id;

    @Column(name = "case_Id", length = 20)
    private String caseId;

    @Column(name = "contract_No", length = 20)
    private String contractNo;

    @Column(name = "feedback_type", length = 1)
    private String feedbackType;

    @Column(name = "feedback_id", length = 32)
    private String feedbackId;

    @Column(name = "is_Valid", length = 6)
    private String isValid;

    @Column(name = "remark", length = 1000)
    private String remark;

    @Column(name = "update_User", length = 20)
    private String updateUser;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "update_Time")
    private Date updateTime;

    public String getId() {
        return Id;
    }

    public void setId(String Id) {
        this.Id = Id;
    }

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

    public String getFeedbackType() {
        return feedbackType;
    }

    public void setFeedbackType(String feedbackType) {
        this.feedbackType = feedbackType;
    }

    public String getFeedbackId() {
        return feedbackId;
    }

    public void setFeedbackId(String feedbackId) {
        this.feedbackId = feedbackId;
    }

    public String getIsValid() {
        return isValid;
    }

    public void setIsValid(String isValid) {
        this.isValid = isValid;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getUpdateUser() {
        return updateUser;
    }

    public void setUpdateUser(String updateUser) {
        this.updateUser = updateUser;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}
