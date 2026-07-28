package com.worldline.wcs.web.casemanager.collectiontasks.dto;

/**
 * 保存催收行动结果。
 *
 * @param collectionId 新生成的催收记录主键
 * @param closeReview  是否应回到任务列表（特殊行动码关闭/转队列后）
 */
public record CollectionActionResponse(String collectionId, boolean closeReview) {
}
