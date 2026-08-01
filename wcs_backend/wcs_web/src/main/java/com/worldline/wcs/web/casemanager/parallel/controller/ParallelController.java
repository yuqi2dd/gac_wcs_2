package com.worldline.wcs.web.casemanager.parallel.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.casemanager.parallel.dto.ParallelOptionsResponse;
import com.worldline.wcs.web.casemanager.parallel.dto.ParallelRequest;
import com.worldline.wcs.web.casemanager.parallel.service.ParallelService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 任务详情功能操作「并行催收」接口。
 * 路径仍挂在 collection-tasks 下，供任务详情抽屉调用。
 */
@RestController
@RequestMapping("/case-manager/collection-tasks")
public class ParallelController {

    private final ParallelService parallelService;

    public ParallelController(ParallelService parallelService) {
        this.parallelService = parallelService;
    }

    /** 并行催收弹窗候选项（对齐旧 PreParallel / RefreshParallelData）。 */
    @GetMapping("/{taskId}/parallel-options")
    public ApiResponse<ParallelOptionsResponse> parallelOptions(
            @PathVariable("taskId") String taskId,
            @RequestParam(value = "stage", required = false) String stage,
            @RequestParam(value = "targetTaskCategoryId", required = false) String targetTaskCategoryId,
            @RequestParam(value = "targetPositionId", required = false) String targetPositionId) {
        return ApiResponse.ok(
                parallelService.parallelOptions(taskId, stage, targetTaskCategoryId, targetPositionId));
    }

    /** 发起并行催收（对齐旧 ParallelTask / ASSIST）。 */
    @PostMapping("/{taskId}/parallel")
    public ApiResponse<Void> parallel(
            @PathVariable("taskId") String taskId, @RequestBody ParallelRequest request) {
        parallelService.parallel(taskId, request);
        return ApiResponse.ok();
    }
}
