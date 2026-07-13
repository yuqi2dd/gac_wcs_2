package com.worldline.wcs.web.casemanager.sensitiveinfoapproval.dto;

import java.util.List;

/**
 * 敏感信息审批批量处理结果，前端据此展示成功和失败数量。
 */
public record SensitiveInfoApprovalDecisionResult(
        int successCount,
        int failCount,
        List<String> failMessages) {
}
