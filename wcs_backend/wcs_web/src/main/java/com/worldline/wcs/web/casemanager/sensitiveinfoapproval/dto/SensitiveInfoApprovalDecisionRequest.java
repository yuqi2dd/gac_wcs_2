package com.worldline.wcs.web.casemanager.sensitiveinfoapproval.dto;

import java.util.List;

/**
 * 敏感信息审批提交请求，支持单笔和批量审批共用同一接口。
 */
public class SensitiveInfoApprovalDecisionRequest {

    private List<String> approvalIds;
    private String approvalAction;
    private String approvalReason;

    public List<String> getApprovalIds() {
        return approvalIds;
    }

    public void setApprovalIds(List<String> approvalIds) {
        this.approvalIds = approvalIds;
    }

    public String getApprovalAction() {
        return approvalAction;
    }

    public void setApprovalAction(String approvalAction) {
        this.approvalAction = approvalAction;
    }

    public String getApprovalReason() {
        return approvalReason;
    }

    public void setApprovalReason(String approvalReason) {
        this.approvalReason = approvalReason;
    }
}
