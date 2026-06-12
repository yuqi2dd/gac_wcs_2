package net.atos.wcs.entity.desensitization;

import java.util.Date;

import net.atos.wcs.desensitization.DesensitizationConstants;

/**
 * 敏感信息查看审批实体类
 */
public class DesensitizationApproval implements java.io.Serializable {

    private String id;                    // 主键ID
    private String userId;                // 申请用户ID
    private String userName;              // 申请用户姓名
    private String contractNo;            // 合同号
    private String customerName;          // 客户姓名
    private String approvalStatus;        // 审批状态：PENDING(待审批)、APPROVED(审批通过)、REJECTED(拒绝)
    private String approverId;            // 审批人用户ID
    private String approverName;          // 审批人姓名
    private Date applyTime;               // 申请时间
    private Date approvalTime;            // 审批时间
    private String approvalReason;        // 审批意见
    private Date validStartTime;          // 有效开始时间
    private Date validEndTime;            // 有效结束时间
    private Date createTime;              // 创建时间
    private Date updateTime;              // 更新时间

    public DesensitizationApproval() {
    }

    public DesensitizationApproval(String id, String userId, String contractNo, String approvalStatus) {
        this.id = id;
        this.userId = userId;
        this.contractNo = contractNo;
        this.approvalStatus = approvalStatus;
    }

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

    // 业务方法

    /**
     * 是否为待审批状态
     */
    public boolean isPending() {
        return DesensitizationConstants.ApprovalStatus.PENDING.is(this.approvalStatus);
    }

    /**
     * 是否为已审批状态
     */
    public boolean isApproved() {
        return DesensitizationConstants.ApprovalStatus.APPROVED.is(this.approvalStatus);
    }

    /**
     * 是否为拒绝状态
     */
    public boolean isRejected() {
        return DesensitizationConstants.ApprovalStatus.REJECTED.is(this.approvalStatus);
    }

    /**
     * 是否在有效期内
     */
    public boolean isInValidPeriod() {
        if (!isApproved()) {
            return false;
        }

        Date now = new Date();
        return (validStartTime == null || validStartTime.before(now) || validStartTime.equals(now))
                && (validEndTime == null || validEndTime.after(now));
    }

    /**
     * 审批
     */
    public void approve(String approverId,String approvalAction, String approverName, String reason) {
        this.approvalStatus = approvalAction;
        this.approverId = approverId;
        this.approverName = approverName;
        this.approvalReason = reason;
        this.approvalTime = new Date();
        this.updateTime = new Date();
    }

}
