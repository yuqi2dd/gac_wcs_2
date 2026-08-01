package com.worldline.wcs.web.casemanager.transfer.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.casemanager.transfer.dto.TransferOptionsResponse;
import com.worldline.wcs.web.casemanager.transfer.dto.TransferRequest;
import com.worldline.wcs.web.casemanager.transfer.service.TransferService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 任务详情功能操作「转发」接口。
 * 路径仍挂在 collection-tasks 下，供任务详情抽屉调用。
 */
@RestController
@RequestMapping("/case-manager/collection-tasks")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    /** 转发弹窗候选项（对齐旧 PreTransfer / QueryPosition / QueryUser）。 */
    @GetMapping("/transfer-options")
    public ApiResponse<TransferOptionsResponse> transferOptions(
            @RequestParam("taskId") String taskId,
            @RequestParam(value = "targetTaskCategoryId", required = false) String targetTaskCategoryId,
            @RequestParam(value = "targetPositionId", required = false) String targetPositionId) {
        return ApiResponse.ok(
                transferService.transferOptions(taskId, targetTaskCategoryId, targetPositionId));
    }

    /** 执行任务转发：关旧建新（对齐旧 Transfer / transferCase）。 */
    @PostMapping("/transfer")
    public ApiResponse<Void> transfer(@RequestBody TransferRequest request) {
        transferService.transfer(request);
        return ApiResponse.ok();
    }
}
