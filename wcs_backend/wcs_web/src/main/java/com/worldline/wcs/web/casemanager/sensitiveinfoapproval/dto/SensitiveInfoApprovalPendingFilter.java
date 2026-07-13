package com.worldline.wcs.web.casemanager.sensitiveinfoapproval.dto;

/**
 * 敏感信息待审批列表的查询条件，字段直接对应页面查询区。
 */
public class SensitiveInfoApprovalPendingFilter {

    private String applyUserId;
    private String applyUserName;
    private String contractNo;

    public String getApplyUserId() {
        return applyUserId;
    }

    public void setApplyUserId(String applyUserId) {
        this.applyUserId = applyUserId;
    }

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
}
