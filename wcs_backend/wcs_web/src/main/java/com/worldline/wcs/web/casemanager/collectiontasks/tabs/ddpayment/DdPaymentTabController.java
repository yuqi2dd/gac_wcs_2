package com.worldline.wcs.web.casemanager.collectiontasks.tabs.ddpayment;

import com.worldline.wcs.base.model.ApiResponse;
import java.nio.charset.StandardCharsets;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wcs/case-manager/collection-tasks/tabs/dd-payment")
public class DdPaymentTabController {

    private final DdPaymentTabService ddPaymentTabService;

    public DdPaymentTabController(DdPaymentTabService ddPaymentTabService) {
        this.ddPaymentTabService = ddPaymentTabService;
    }

    @GetMapping
    public ApiResponse<DdPaymentTabDto> detail(
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestParam("caseId") String caseId,
            @RequestParam(value = "deductionResult", required = false) String deductionResult,
            @RequestParam(value = "taskId", required = false) String taskId,
            @RequestParam(value = "taskCategoryId", required = false) String taskCategoryId) {
        return ApiResponse.ok(ddPaymentTabService.detail(caseId, deductionResult, taskId, taskCategoryId, positionId));
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestParam("caseId") String caseId,
            @RequestParam(value = "deductionResult", required = false) String deductionResult,
            @RequestParam(value = "taskId", required = false) String taskId,
            @RequestParam(value = "taskCategoryId", required = false) String taskCategoryId) {
        DdPaymentExportResult result = ddPaymentTabService.export(caseId, deductionResult, taskId, taskCategoryId, positionId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(result.fileName(), StandardCharsets.UTF_8)
                        .build()
                        .toString())
                .contentType(MediaType.parseMediaType("application/vnd.ms-excel"))
                .body(result.content());
    }
}
