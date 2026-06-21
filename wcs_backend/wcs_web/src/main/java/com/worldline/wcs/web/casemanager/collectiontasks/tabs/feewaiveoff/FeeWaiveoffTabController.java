package com.worldline.wcs.web.casemanager.collectiontasks.tabs.feewaiveoff;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.feewaiveoff.FeeWaiveoffTabRequests.ApplyRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.feewaiveoff.FeeWaiveoffTabRequests.CancelRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/case-manager/collection-tasks/tabs/fee-waiveoff")
public class FeeWaiveoffTabController {

    private final FeeWaiveoffTabService feeWaiveoffTabService;

    public FeeWaiveoffTabController(FeeWaiveoffTabService feeWaiveoffTabService) {
        this.feeWaiveoffTabService = feeWaiveoffTabService;
    }

    @GetMapping("/detail")
    public ApiResponse<FeeWaiveoffTabDto> detail(
            @RequestParam("taskId") String taskId,
            @RequestParam("caseId") String caseId,
            @RequestParam("contractId") String contractId) {
        return ApiResponse.ok(feeWaiveoffTabService.detail(taskId, caseId, contractId));
    }

    @PostMapping("/apply")
    public ApiResponse<Void> apply(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestBody ApplyRequest request) {
        feeWaiveoffTabService.apply(userId, positionId, request);
        return ApiResponse.ok();
    }

    @PostMapping("/cancel")
    public ApiResponse<Void> cancel(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestBody CancelRequest request) {
        feeWaiveoffTabService.cancel(userId, request);
        return ApiResponse.ok();
    }

    @GetMapping("/cancel/{waiveoffId}")
    public ApiResponse<FeeWaiveoffTabService.CancelDetailDto> cancelDetail(
            @PathVariable("waiveoffId") String waiveoffId) {
        return ApiResponse.ok(feeWaiveoffTabService.cancelDetail(waiveoffId));
    }

    @PostMapping("/resync/{waiveoffId}")
    public ApiResponse<Void> resync(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @PathVariable("waiveoffId") String waiveoffId) {
        feeWaiveoffTabService.resync(userId, waiveoffId);
        return ApiResponse.ok();
    }
}
