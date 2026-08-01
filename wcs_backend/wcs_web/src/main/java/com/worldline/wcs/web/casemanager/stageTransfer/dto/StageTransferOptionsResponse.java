package com.worldline.wcs.web.casemanager.stageTransfer.dto;

import java.util.List;

/**
 * 任务详情「转阶段申请」弹窗候选项。
 * 对齐旧 StageTransfer.PreStageTransfer。
 */
public record StageTransferOptionsResponse(
        String taskId,
        String caseId,
        String contractNo,
        /** 展示用：案型中文/队列中文 */
        String currentStageLabel,
        /** 写入 BD_STAGE_APPLICATION.CURRENT_STAGE，对齐旧 hidden currStage（仅案型中文） */
        String currStage,
        String taskAssignee,
        String absFlag,
        String parentPositionId,
        List<StageTransferOptionDto> stageOptions,
        List<StageTransferOptionDto> approvers) {}
