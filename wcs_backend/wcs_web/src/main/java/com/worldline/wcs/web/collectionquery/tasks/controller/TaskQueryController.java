package com.worldline.wcs.web.collectionquery.tasks.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.collectionquery.tasks.dto.TaskQueryDtos.TaskCustomerExportRequest;
import com.worldline.wcs.web.collectionquery.tasks.dto.TaskQueryDtos.TaskParallelOptionsResponse;
import com.worldline.wcs.web.collectionquery.tasks.dto.TaskQueryDtos.TaskParallelRequest;
import com.worldline.wcs.web.collectionquery.tasks.dto.TaskQueryDtos.TaskParallelResponse;
import com.worldline.wcs.web.collectionquery.tasks.dto.TaskQueryDtos.TaskQueryOptionsResponse;
import com.worldline.wcs.web.collectionquery.tasks.dto.TaskQueryDtos.TaskQueryRequest;
import com.worldline.wcs.web.collectionquery.tasks.dto.TaskQueryDtos.TaskQueryResponse;
import com.worldline.wcs.web.collectionquery.tasks.service.TaskQueryService;
import java.nio.charset.StandardCharsets;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 催收任务查询菜单的 REST 入口。
 */
@RestController
@RequestMapping("/collection-query/tasks")
public class TaskQueryController {

    private final TaskQueryService taskQueryService;

    public TaskQueryController(TaskQueryService taskQueryService) {
        this.taskQueryService = taskQueryService;
    }

    /**
     * 分页查询催收任务列表。
     */
    @PostMapping("/query")
    public ApiResponse<TaskQueryResponse> query(@RequestBody(required = false) TaskQueryRequest request) {
        return ApiResponse.ok(taskQueryService.query(request));
    }

    /**
     * 查询页面及批量并行弹窗的下拉项。
     */
    @GetMapping("/options")
    public ApiResponse<TaskQueryOptionsResponse> options() {
        return ApiResponse.ok(taskQueryService.options());
    }

    /**
     * 导出当前筛选条件下的任务列表。
     */
    @PostMapping("/export")
    public ResponseEntity<byte[]> export(@RequestBody(required = false) TaskQueryRequest request) {
        byte[] content = taskQueryService.export(request);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename("collection-task-query.csv", StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(content);
    }

    /**
     * 导出客户资料，单选返回 docx，多选返回 zip。
     */
    @PostMapping("/customer-export")
    public ResponseEntity<byte[]> customerExport(@RequestBody TaskCustomerExportRequest request) {
        TaskQueryService.BinaryFilePayload payload = taskQueryService.customerExport(request);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(payload.fileName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(payload.mediaType())
                .body(payload.content());
    }

    /**
     * 查询批量并行催收弹窗的目标阶段、队列、岗位和处理人。
     */
    @GetMapping("/parallel-options")
    public ApiResponse<TaskParallelOptionsResponse> parallelOptions(
            @RequestParam(value = "stage", required = false) String stage,
            @RequestParam(value = "targetTaskCategoryId", required = false) String targetTaskCategoryId,
            @RequestParam(value = "targetPositionId", required = false) String targetPositionId) {
        return ApiResponse.ok(taskQueryService.parallelOptions(stage, targetTaskCategoryId, targetPositionId));
    }

    /**
     * 批量发起并行催收任务。
     */
    @PostMapping("/parallel")
    public ApiResponse<TaskParallelResponse> parallel(@RequestBody TaskParallelRequest request) {
        return ApiResponse.ok(taskQueryService.parallel(request));
    }
}
