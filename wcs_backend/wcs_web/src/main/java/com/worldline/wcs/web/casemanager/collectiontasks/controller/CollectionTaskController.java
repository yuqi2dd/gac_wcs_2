package com.worldline.wcs.web.casemanager.collectiontasks.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskBatchDesensitizationRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskBatchDesensitizationResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskCategoryDto;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskCloseRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskDetailDto;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskNextTaskResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskQueryRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskQueryResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskTransferOptionsResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskTransferRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.service.CollectionTaskService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/case-manager/collection-tasks")
public class CollectionTaskController {

    private final CollectionTaskService collectionTaskService;

    public CollectionTaskController(CollectionTaskService collectionTaskService) {
        this.collectionTaskService = collectionTaskService;
    }

    @GetMapping("/categories")
    public ApiResponse<List<CollectionTaskCategoryDto>> categories() {
        return ApiResponse.ok(collectionTaskService.categories());
    }

    @PostMapping("/query")
    public ApiResponse<CollectionTaskQueryResponse> query(
            @RequestBody(required = false) CollectionTaskQueryRequest request) {
        return ApiResponse.ok(collectionTaskService.query(request));
    }

    @GetMapping("/detail/{taskId}")
    public ApiResponse<CollectionTaskDetailDto> detail(
            @PathVariable("taskId") String taskId,
            @RequestParam(value = "taskCategoryId", required = false) String taskCategoryId,
            @RequestParam(value = "type", required = false) String type) {
        return ApiResponse.ok(collectionTaskService.detail(taskId, taskCategoryId, type));
    }

    @PostMapping("/next-task")
    public ApiResponse<CollectionTaskNextTaskResponse> nextTask(
            @RequestBody CollectionTaskQueryRequest request,
            @RequestParam("currentTaskId") String currentTaskId) {
        return ApiResponse.ok(collectionTaskService.nextTask(currentTaskId, request));
    }

    @GetMapping("/transfer-options")
    public ApiResponse<CollectionTaskTransferOptionsResponse> transferOptions(
            @RequestParam("taskId") String taskId,
            @RequestParam(value = "targetTaskCategoryId", required = false) String targetTaskCategoryId,
            @RequestParam(value = "targetPositionId", required = false) String targetPositionId) {
        return ApiResponse.ok(collectionTaskService.transferOptions(taskId, targetTaskCategoryId, targetPositionId));
    }

    @PostMapping("/transfer")
    public ApiResponse<Void> transfer(@RequestBody CollectionTaskTransferRequest request) {
        collectionTaskService.transfer(request);
        return ApiResponse.ok();
    }

    @PostMapping("/close-manual")
    public ApiResponse<Void> closeManual(@RequestBody CollectionTaskCloseRequest request) {
        collectionTaskService.closeManual(request);
        return ApiResponse.ok();
    }

    @PostMapping("/close-closing")
    public ApiResponse<Void> closeClosing(@RequestBody CollectionTaskCloseRequest request) {
        collectionTaskService.closeClosing(request);
        return ApiResponse.ok();
    }

    @PostMapping("/batch-desensitization")
    public ApiResponse<CollectionTaskBatchDesensitizationResponse> batchDesensitization(
            @RequestBody CollectionTaskBatchDesensitizationRequest request) {
        return ApiResponse.ok(collectionTaskService.batchDesensitization(request));
    }
}
