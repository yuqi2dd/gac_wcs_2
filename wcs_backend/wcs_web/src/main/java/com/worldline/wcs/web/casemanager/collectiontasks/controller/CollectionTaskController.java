package com.worldline.wcs.web.casemanager.collectiontasks.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CarInfoImportResultDto;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskBatchDesensitizationRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskBatchDesensitizationResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskCategoryDto;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskCloseRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskDetailDto;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskNextTaskResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskQueryRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskQueryResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.service.CarInfoImportService;
import com.worldline.wcs.web.casemanager.collectiontasks.service.CollectionTaskService;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 任务处理菜单接口（列表/详情/关闭/导入等）。
 * 功能操作按钮（转发、并行、短信、信函、转阶段、催收行动等）已拆到独立 Controller。
 */
@RestController
@RequestMapping("/case-manager/collection-tasks")
public class CollectionTaskController {

    private final CollectionTaskService collectionTaskService;
    private final CarInfoImportService carInfoImportService;

    public CollectionTaskController(
            CollectionTaskService collectionTaskService, CarInfoImportService carInfoImportService) {
        this.collectionTaskService = collectionTaskService;
        this.carInfoImportService = carInfoImportService;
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

    /**
     * 下载车辆信息导入模板（对齐旧 DownloadTemp）。
     */
    @GetMapping("/car-info-import/template")
    public ResponseEntity<byte[]> downloadCarInfoImportTemplate() {
        return carInfoImportService.downloadTemplate();
    }

    /**
     * 上传并导入车辆信息（对齐旧 ImportCollection，queryType=tasklist）。
     */
    @PostMapping(value = "/car-info-import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<CarInfoImportResultDto> importCarInfo(
            @RequestParam("file") MultipartFile file,
            @RequestParam("taskCategoryId") String taskCategoryId,
            @RequestParam("type") String type) {
        return ApiResponse.ok(carInfoImportService.importCarInfo(file, taskCategoryId, type));
    }
}
