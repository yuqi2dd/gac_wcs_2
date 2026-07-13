package com.worldline.wcs.web.casemanager.sensitiveinfoapproval.dto;

/**
 * 敏感信息审批列表行数据，兼容待审批和审批历史两个列表。
 */
public record SensitiveInfoApprovalRow(
        String id,
        String userId,
        String userName,
        String contractNo,
        String customerName,
        String approvalStatus,
        String approvalStatusLabel,
        String approverId,
        String approverName,
        String applyTime,
        String approvalTime,
        String approvalReason,
        String validStartTime,
        String validEndTime) {
}
