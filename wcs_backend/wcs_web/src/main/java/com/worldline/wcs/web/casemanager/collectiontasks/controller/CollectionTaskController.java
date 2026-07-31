package com.worldline.wcs.web.casemanager.collectiontasks.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CarInfoImportResultDto;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionActionOptionsResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionActionRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionActionResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionParallelOptionsResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionParallelRequest;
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
import com.worldline.wcs.web.casemanager.collectiontasks.service.CarInfoImportService;
import com.worldline.wcs.web.casemanager.collectiontasks.service.CollectionActionService;
import com.worldline.wcs.web.casemanager.collectiontasks.service.CollectionParallelService;
import com.worldline.wcs.web.casemanager.collectiontasks.service.CollectionTaskService;
import com.worldline.wcs.web.casemanager.collectiontasks.service.TransferService;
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
 * 任务处理菜单接口。
 */
@RestController
@RequestMapping("/case-manager/collection-tasks")
public class CollectionTaskController {

    private final CollectionTaskService collectionTaskService;
    private final CollectionActionService collectionActionService;
    private final CollectionParallelService collectionParallelService;
    private final TransferService transferService;
    private final CarInfoImportService carInfoImportService;

    public CollectionTaskController(
            CollectionTaskService collectionTaskService,
            CollectionActionService collectionActionService,
            CollectionParallelService collectionParallelService,
            TransferService transferService,
            CarInfoImportService carInfoImportService) {
        this.collectionTaskService = collectionTaskService;
        this.collectionActionService = collectionActionService;
        this.collectionParallelService = collectionParallelService;
        this.transferService = transferService;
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

    /**
     * 催收行动表单选项：行动代码、联系人、联系方式与业务时间。
     */
    @GetMapping("/{taskId}/action-options")
    public ApiResponse<CollectionActionOptionsResponse> actionOptions(
            @PathVariable("taskId") String taskId) {
        return ApiResponse.ok(collectionActionService.actionOptions(taskId));
    }

    /**
     * 保存催收行动记录，并将任务标记为已处理。
     */
    @PostMapping("/{taskId}/collection-action")
    public ApiResponse<CollectionActionResponse> saveCollectionAction(
            @PathVariable("taskId") String taskId,
            @RequestBody CollectionActionRequest request) {
        return ApiResponse.ok(collectionActionService.save(taskId, request));
    }

    @PostMapping("/next-task")
    public ApiResponse<CollectionTaskNextTaskResponse> nextTask(
            @RequestBody CollectionTaskQueryRequest request,
            @RequestParam("currentTaskId") String currentTaskId) {
        return ApiResponse.ok(collectionTaskService.nextTask(currentTaskId, request));
    }

    /**
     * 转发弹窗候选项（对齐旧 PreTransfer / QueryPosition / QueryUser）。
     */
    @GetMapping("/transfer-options")
    public ApiResponse<CollectionTaskTransferOptionsResponse> transferOptions(
            @RequestParam("taskId") String taskId,
            @RequestParam(value = "targetTaskCategoryId", required = false) String targetTaskCategoryId,
            @RequestParam(value = "targetPositionId", required = false) String targetPositionId) {
        return ApiResponse.ok(transferService.transferOptions(taskId, targetTaskCategoryId, targetPositionId));
    }

    /**
     * 执行任务转发：关旧建新（对齐旧 Transfer / transferCase）。
     */
    @PostMapping("/transfer")
    public ApiResponse<Void> transfer(@RequestBody CollectionTaskTransferRequest request) {
        transferService.transfer(request);
        return ApiResponse.ok();
    }

    /**
     * 并行催收弹窗候选项（对齐旧 PreParallel / RefreshParallelData）。
     */
    @GetMapping("/{taskId}/parallel-options")
    public ApiResponse<CollectionParallelOptionsResponse> parallelOptions(
            @PathVariable("taskId") String taskId,
            @RequestParam(value = "stage", required = false) String stage,
            @RequestParam(value = "targetTaskCategoryId", required = false) String targetTaskCategoryId,
            @RequestParam(value = "targetPositionId", required = false) String targetPositionId) {
        return ApiResponse.ok(collectionParallelService.parallelOptions(
                taskId, stage, targetTaskCategoryId, targetPositionId));
    }

    /**
     * 发起并行催收（对齐旧 ParallelTask / ASSIST）。
     */
    @PostMapping("/{taskId}/parallel")
    public ApiResponse<Void> parallel(
            @PathVariable("taskId") String taskId,
            @RequestBody CollectionParallelRequest request) {
        collectionParallelService.parallel(taskId, request);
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
