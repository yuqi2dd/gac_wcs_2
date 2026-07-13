package com.worldline.wcs.web.casemanager.sensitiveinfoapproval.dto;

/**
 * 敏感信息审批历史的查询条件，审批状态仅允许已通过或已拒绝。
 */
public class SensitiveInfoApprovalHistoryFilter {

    private String applyUserName;
    private String contractNo;
    private String approvalStatus;

    public String getApplyUserName() {
        return applyUserName;
    }

    public void setApplyUserName(String applyUserName) {
        this.applyUserName = applyUserName;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }
}
