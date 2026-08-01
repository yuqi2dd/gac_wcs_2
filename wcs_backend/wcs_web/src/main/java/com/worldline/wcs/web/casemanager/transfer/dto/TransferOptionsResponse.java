package com.worldline.wcs.web.casemanager.transfer.dto;

import java.util.List;

/**
 * 任务转发候选项响应。
 * lastUpdateTime 供提交时乐观锁校验（对齐旧 TaskStateCheckRule）。
 */
public record TransferOptionsResponse(
        String taskId,
        String currentTaskCategoryId,
        String selectedTaskCategoryId,
        String selectedPositionId,
        String lastUpdateTime,
        List<TransferOptionDto> taskCategories,
        List<TransferOptionDto> positions,
        List<TransferOptionDto> users) {
}
