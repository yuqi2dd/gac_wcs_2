package com.worldline.wcs.web.casemanager.collectiontasks.dto;

import java.util.List;

/**
 * 任务详情「并行催收」弹窗候选项。
 * stages 已排除同案未关闭任务已占用的阶段。
 */
public record CollectionParallelOptionsResponse(
        String taskId,
        String caseId,
        String currentStages,
        String currentAssignee,
        List<CollectionParallelOptionDto> stages,
        String selectedStage,
        List<CollectionParallelOptionDto> categories,
        String selectedTaskCategoryId,
        List<CollectionParallelOptionDto> positions,
        String selectedPositionId,
        List<CollectionParallelOptionDto> users) {
}
