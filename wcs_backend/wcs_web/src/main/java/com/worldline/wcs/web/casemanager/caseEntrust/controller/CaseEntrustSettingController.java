package com.worldline.wcs.web.casemanager.caseEntrust.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.casemanager.caseEntrust.dto.CaseEntrustCancelRequest;
import com.worldline.wcs.web.casemanager.caseEntrust.dto.CaseEntrustPreloadRequest;
import com.worldline.wcs.web.casemanager.caseEntrust.dto.CaseEntrustPreloadResponse;
import com.worldline.wcs.web.casemanager.caseEntrust.dto.CaseEntrustSettingInitResponse;
import com.worldline.wcs.web.casemanager.caseEntrust.dto.CaseEntrustSettingQueryRequest;
import com.worldline.wcs.web.casemanager.caseEntrust.dto.CaseEntrustSettingQueryResponse;
import com.worldline.wcs.web.casemanager.caseEntrust.dto.CaseEntrustSubmitRequest;
import com.worldline.wcs.web.casemanager.caseEntrust.service.CaseEntrustSettingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/case-manager/case-entrust-setting")
public class CaseEntrustSettingController {

    private final CaseEntrustSettingService caseEntrustSettingService;

    public CaseEntrustSettingController(CaseEntrustSettingService caseEntrustSettingService) {
        this.caseEntrustSettingService = caseEntrustSettingService;
    }

    @GetMapping("/init")
    public ApiResponse<CaseEntrustSettingInitResponse> init(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId) {
        return ApiResponse.ok(caseEntrustSettingService.init(userId, positionId));
    }

    @PostMapping("/query")
    public ApiResponse<CaseEntrustSettingQueryResponse> query(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestBody(required = false) CaseEntrustSettingQueryRequest request) {
        return ApiResponse.ok(caseEntrustSettingService.query(userId, positionId, request));
    }

    @PostMapping("/pre-entrust")
    public ApiResponse<CaseEntrustPreloadResponse> preEntrust(
            @RequestBody CaseEntrustPreloadRequest request) {
        return ApiResponse.ok(caseEntrustSettingService.preEntrust(request));
    }

    @PostMapping("/entrust")
    public ApiResponse<Void> entrust(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestBody CaseEntrustSubmitRequest request) {
        caseEntrustSettingService.entrust(userId, positionId, request);
        return ApiResponse.ok();
    }

    @PostMapping("/cancel")
    public ApiResponse<Void> cancel(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestBody CaseEntrustCancelRequest request) {
        caseEntrustSettingService.cancel(userId, positionId, request);
        return ApiResponse.ok();
    }
}
