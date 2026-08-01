package com.worldline.wcs.web.casemanager.parallel.dto;

import java.util.List;

/**
 * 任务详情「并行催收」弹窗候选项。
 * stages 已排除同案未关闭任务已占用的阶段。
 */
public record ParallelOptionsResponse(
        String taskId,
        String caseId,
        String currentStages,
        String currentAssignee,
        List<ParallelOptionDto> stages,
        String selectedStage,
        List<ParallelOptionDto> categories,
        String selectedTaskCategoryId,
        List<ParallelOptionDto> positions,
        String selectedPositionId,
        List<ParallelOptionDto> users) {
}
