package com.worldline.wcs.web.casemanager.mandatorycoll.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollBatchActionResult;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollBatchUpdateRequest;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollCreateQueryRequest;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollCreateRow;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollHistoryRow;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollManageQueryRequest;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollManageRow;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollStageOption;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollSubmitRequest;
import com.worldline.wcs.web.casemanager.mandatorycoll.service.MandatoryCollService;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wcs/case-manager/mandatory-coll")
public class MandatoryCollController {

    private final MandatoryCollService mandatoryCollService;

    public MandatoryCollController(MandatoryCollService mandatoryCollService) {
        this.mandatoryCollService = mandatoryCollService;
    }

    @GetMapping("/stages")
    public ApiResponse<List<MandatoryCollStageOption>> stages() {
        return ApiResponse.ok(mandatoryCollService.stages());
    }

    @PostMapping("/create/query")
    public ApiResponse<PageInfo<MandatoryCollCreateRow>> queryCreate(
            @RequestBody(required = false) SearchCommonVO<MandatoryCollCreateQueryRequest> request) {
        return ApiResponse.ok(mandatoryCollService.queryCreate(request));
    }

    @PostMapping("/create/submit")
    public ApiResponse<MandatoryCollBatchActionResult> submitCreate(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestBody MandatoryCollSubmitRequest request) {
        return ApiResponse.ok(mandatoryCollService.submitCreate(userId, positionId, request));
    }

    @PostMapping("/manage/query")
    public ApiResponse<PageInfo<MandatoryCollManageRow>> queryManage(
            @RequestBody(required = false) SearchCommonVO<MandatoryCollManageQueryRequest> request) {
        return ApiResponse.ok(mandatoryCollService.queryManage(request));
    }

    @PostMapping("/manage/cancel")
    public ApiResponse<MandatoryCollBatchActionResult> cancel(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestBody MandatoryCollSubmitRequest request) {
        return ApiResponse.ok(mandatoryCollService.cancel(userId, positionId, request));
    }

    @PostMapping("/manage/update-stage")
    public ApiResponse<MandatoryCollBatchActionResult> updateStage(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestBody MandatoryCollBatchUpdateRequest request) {
        return ApiResponse.ok(mandatoryCollService.updateStage(userId, positionId, request));
    }

    @GetMapping("/manage/history/{contractNo}")
    public ApiResponse<List<MandatoryCollHistoryRow>> history(@PathVariable("contractNo") String contractNo) {
        return ApiResponse.ok(mandatoryCollService.history(contractNo));
    }
}
