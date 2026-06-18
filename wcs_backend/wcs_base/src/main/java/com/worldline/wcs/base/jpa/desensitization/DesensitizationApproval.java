package com.worldline.wcs.base.jpa.desensitization;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "SM_DESENSITIZATION_APPROVAL")
public class DesensitizationApproval {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "USER_ID", nullable = false, length = 255)
    private String userId;

    @Column(name = "USER_NAME", length = 255)
    private String userName;

    @Column(name = "CONTRACT_NO", nullable = false, length = 50)
    private String contractNo;

    @Column(name = "CUSTOMER_NAME", length = 255)
    private String customerName;

    @Column(name = "APPROVAL_STATUS", nullable = false, length = 20)
    private String approvalStatus;

    @Column(name = "APPROVER_ID", length = 255)
    private String approverId;

    @Column(name = "APPROVER_NAME", length = 255)
    private String approverName;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "APPLY_TIME", nullable = false)
    private Date applyTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "APPROVAL_TIME")
    private Date approvalTime;

    @Column(name = "APPROVAL_REASON", length = 500)
    private String approvalReason;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "VALID_START_TIME")
    private Date validStartTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "VALID_END_TIME")
    private Date validEndTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_TIME", nullable = false)
    private Date createTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATE_TIME", nullable = false)
    private Date updateTime;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public String getApproverId() {
        return approverId;
    }

    public void setApproverId(String approverId) {
        this.approverId = approverId;
    }

    public String getApproverName() {
        return approverName;
    }

    public void setApproverName(String approverName) {
        this.approverName = approverName;
    }

    public Date getApplyTime() {
        return applyTime;
    }

    public void setApplyTime(Date applyTime) {
        this.applyTime = applyTime;
    }

    public Date getApprovalTime() {
        return approvalTime;
    }

    public void setApprovalTime(Date approvalTime) {
        this.approvalTime = approvalTime;
    }

    public String getApprovalReason() {
        return approvalReason;
    }

    public void setApprovalReason(String approvalReason) {
        this.approvalReason = approvalReason;
    }

    public Date getValidStartTime() {
        return validStartTime;
    }

    public void setValidStartTime(Date validStartTime) {
        this.validStartTime = validStartTime;
    }

    public Date getValidEndTime() {
        return validEndTime;
    }

    public void setValidEndTime(Date validEndTime) {
        this.validEndTime = validEndTime;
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
}
