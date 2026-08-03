package com.worldline.wcs.web.outsource.assignbatch;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.AssignRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.AssignResponse;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.CancelAssignRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.CheckAssignRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.CheckAssignResponse;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.DownloadRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.PreAssignRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.PreAssignResponse;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.RegionQueryResponse;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.ResultOptionsResponse;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.ResultQueryRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.ResultQueryResponse;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.UpdateDueDateBatchRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.UpdateDueDateRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.UpdatePlacTypeBatchRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.UpdatePlacTypeRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.UpdatePlacTypeResponse;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.UpdatePositionBatchRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.UpdatePositionBatchResponse;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.UpdatePositionRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchService.ExportResult;
import java.nio.charset.StandardCharsets;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 批量外包派案 REST 入口：区域汇总、预派案、结果筛选、三要素调整、派案校验与确认、取消与导出。
 */
@RestController
@RequestMapping("/outsource/assign-batch")
public class AssignBatchController {

    private final AssignBatchService assignBatchService;

    public AssignBatchController(AssignBatchService assignBatchService) {
        this.assignBatchService = assignBatchService;
    }

    /**
     * 区域汇总页：按区域统计可派案件与当前预派案数量。
     */
    @GetMapping("/regions")
    public ApiResponse<RegionQueryResponse> regions() {
        return ApiResponse.ok(assignBatchService.queryRegions());
    }

    /**
     * 结果页下拉：区域/省市区、外包类型、外包岗位。
     */
    @GetMapping("/options")
    public ApiResponse<ResultOptionsResponse> options() {
        return ApiResponse.ok(assignBatchService.resultOptions());
    }

    /**
     * 对勾选区域执行预派案，写入 PM_OUTSOURCE_CASE(status=P)。
     */
    @PostMapping("/pre-assign")
    public ApiResponse<PreAssignResponse> preAssign(@RequestBody PreAssignRequest request) {
        return ApiResponse.ok(assignBatchService.preAssign(request));
    }

    /**
     * 分页查询当前岗位权限下的预派案结果。
     */
    @PostMapping("/result/query")
    public ApiResponse<ResultQueryResponse> queryResult(
            @RequestBody(required = false) ResultQueryRequest request) {
        return ApiResponse.ok(assignBatchService.queryResult(request));
    }

    /** 单笔修改外包岗位。 */
    @PostMapping("/update-position")
    public ApiResponse<Void> updatePosition(@RequestBody UpdatePositionRequest request) {
        assignBatchService.updatePosition(request);
        return ApiResponse.ok();
    }

    /** 批量修改外包岗位；返回与历史同公司重复的合同。 */
    @PostMapping("/update-position-batch")
    public ApiResponse<UpdatePositionBatchResponse> updatePositionBatch(
            @RequestBody UpdatePositionBatchRequest request) {
        return ApiResponse.ok(assignBatchService.updatePositionBatch(request));
    }

    /** 单笔修改退案日期。 */
    @PostMapping("/update-due-date")
    public ApiResponse<Void> updateDueDate(@RequestBody UpdateDueDateRequest request) {
        assignBatchService.updateDueDate(request);
        return ApiResponse.ok();
    }

    /** 批量修改退案日期。 */
    @PostMapping("/update-due-date-batch")
    public ApiResponse<Void> updateDueDateBatch(@RequestBody UpdateDueDateBatchRequest request) {
        assignBatchService.updateDueDateBatch(request);
        return ApiResponse.ok();
    }

    /** 单笔修改外包类型并重算外包金额。 */
    @PostMapping("/update-plac-type")
    public ApiResponse<UpdatePlacTypeResponse> updatePlacType(@RequestBody UpdatePlacTypeRequest request) {
        return ApiResponse.ok(assignBatchService.updatePlacType(request));
    }

    /** 批量修改外包类型。 */
    @PostMapping("/update-plac-type-batch")
    public ApiResponse<Void> updatePlacTypeBatch(@RequestBody UpdatePlacTypeBatchRequest request) {
        assignBatchService.updatePlacTypeBatch(request);
        return ApiResponse.ok();
    }

    /**
     * 派案前校验：退案日期是否落在外包公司合同有效期内。
     */
    @PostMapping("/check-assign")
    public ApiResponse<CheckAssignResponse> checkAssign(@RequestBody CheckAssignRequest request) {
        return ApiResponse.ok(assignBatchService.checkAssign(request));
    }

    /**
     * 确认派案（ALL/PART）：关预外包任务、开目标队列任务、写佣金快照并通知外包岗位用户。
     */
    @PostMapping("/assign")
    public ApiResponse<AssignResponse> assign(@RequestBody AssignRequest request) {
        return ApiResponse.ok(assignBatchService.assign(request));
    }

    /** 取消勾选案件的预派案状态。 */
    @PostMapping("/cancel")
    public ApiResponse<Void> cancel(@RequestBody CancelAssignRequest request) {
        assignBatchService.cancelAssign(request);
        return ApiResponse.ok();
    }

    /** 导出派案结果 Excel。 */
    @PostMapping("/download")
    public ResponseEntity<byte[]> download(@RequestBody DownloadRequest request) {
        ExportResult result = assignBatchService.download(request);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(result.fileName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.parseMediaType("application/vnd.ms-excel"))
                .body(result.content());
    }
}
