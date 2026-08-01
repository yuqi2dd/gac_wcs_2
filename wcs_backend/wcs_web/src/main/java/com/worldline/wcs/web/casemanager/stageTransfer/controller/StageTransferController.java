package com.worldline.wcs.web.casemanager.stageTransfer.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.casemanager.stageTransfer.dto.StageTransferOptionsResponse;
import com.worldline.wcs.web.casemanager.stageTransfer.dto.StageTransferRequest;
import com.worldline.wcs.web.casemanager.stageTransfer.service.StageTransferService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 任务详情功能操作「转阶段申请」接口。
 * 路径仍挂在 collection-tasks 下，供任务详情抽屉调用。
 */
@RestController
@RequestMapping("/case-manager/collection-tasks")
public class StageTransferController {

    private final StageTransferService stageTransferService;

    public StageTransferController(StageTransferService stageTransferService) {
        this.stageTransferService = stageTransferService;
    }

    /** 转阶段申请弹窗候选项（对齐旧 StageTransfer.PreStageTransfer）。 */
    @GetMapping("/{taskId}/stage-transfer-options")
    public ApiResponse<StageTransferOptionsResponse> stageTransferOptions(
            @PathVariable("taskId") String taskId) {
        return ApiResponse.ok(stageTransferService.stageTransferOptions(taskId));
    }

    /** 提交转阶段申请（对齐旧 Check + StageTransfer）；不改任务状态。 */
    @PostMapping("/{taskId}/stage-transfer")
    public ApiResponse<Void> stageTransfer(
            @PathVariable("taskId") String taskId, @RequestBody StageTransferRequest request) {
        stageTransferService.stageTransfer(taskId, request);
        return ApiResponse.ok();
    }
}
