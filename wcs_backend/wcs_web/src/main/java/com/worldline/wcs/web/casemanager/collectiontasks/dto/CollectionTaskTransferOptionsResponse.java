package com.worldline.wcs.web.casemanager.collectiontasks.dto;

import java.util.List;

/**
 * 任务转发候选项响应。
 * lastUpdateTime 供提交时乐观锁校验（对齐旧 TaskStateCheckRule）。
 */
public record CollectionTaskTransferOptionsResponse(
        String taskId,
        String currentTaskCategoryId,
        String selectedTaskCategoryId,
        String selectedPositionId,
        String lastUpdateTime,
        List<CollectionTaskTransferOptionDto> taskCategories,
        List<CollectionTaskTransferOptionDto> positions,
        List<CollectionTaskTransferOptionDto> users) {
}
