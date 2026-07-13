package com.worldline.wcs.web.desensitization.auth.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.desensitization.auth.dto.DesensitizationAuthDtos.ApplyRequest;
import com.worldline.wcs.web.desensitization.auth.dto.DesensitizationAuthDtos.ApplyResponse;
import com.worldline.wcs.web.desensitization.auth.dto.DesensitizationAuthDtos.ApprovalStatusResponse;
import com.worldline.wcs.web.desensitization.auth.dto.DesensitizationAuthDtos.BatchApplyRequest;
import com.worldline.wcs.web.desensitization.auth.dto.DesensitizationAuthDtos.BatchApplyResponse;
import com.worldline.wcs.web.desensitization.auth.dto.DesensitizationAuthDtos.EnabledResponse;
import com.worldline.wcs.web.desensitization.auth.dto.DesensitizationAuthDtos.StartViewingRequest;
import com.worldline.wcs.web.desensitization.auth.dto.DesensitizationAuthDtos.StartViewingResponse;
import com.worldline.wcs.web.desensitization.auth.dto.DesensitizationAuthDtos.WhiteListResponse;
import com.worldline.wcs.web.desensitization.auth.service.DesensitizationAuthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 脱敏授权 REST 入口，统一承接白名单、审批状态、申请和查看计时能力。
 */
@RestController
@RequestMapping("/desensitization/auth")
public class DesensitizationAuthController {

    private final DesensitizationAuthService desensitizationAuthService;

    public DesensitizationAuthController(DesensitizationAuthService desensitizationAuthService) {
        this.desensitizationAuthService = desensitizationAuthService;
    }

    /**
     * 校验用户是否在脱敏白名单内；userId 为空时校验当前登录用户。
     */
    @GetMapping("/whitelist")
    public ApiResponse<WhiteListResponse> checkWhiteList(
            @RequestParam(value = "userId", required = false) String userId) {
        return ApiResponse.ok(desensitizationAuthService.checkWhiteList(userId));
    }

    /**
     * 查询脱敏功能总开关，供页面决定是否启用脱敏授权流程。
     */
    @GetMapping("/enabled")
    public ApiResponse<EnabledResponse> checkEnabled() {
        return ApiResponse.ok(desensitizationAuthService.checkEnabled());
    }

    /**
     * 查询指定用户和合同当天最新审批状态。
     */
    @GetMapping("/approval-status")
    public ApiResponse<ApprovalStatusResponse> checkApprovalStatus(
            @RequestParam(value = "userId", required = false) String userId,
            @RequestParam("contractNo") String contractNo) {
        return ApiResponse.ok(desensitizationAuthService.checkApprovalStatus(userId, contractNo));
    }

    /**
     * 提交单合同脱敏查看申请。
     */
    @PostMapping("/apply")
    public ApiResponse<ApplyResponse> submitApply(@RequestBody(required = false) ApplyRequest request) {
        return ApiResponse.ok(desensitizationAuthService.submitApply(request));
    }

    /**
     * 开始一次脱敏查看并写入查看有效期。
     */
    @PostMapping("/start-viewing")
    public ApiResponse<StartViewingResponse> startViewing(
            @RequestBody(required = false) StartViewingRequest request) {
        return ApiResponse.ok(desensitizationAuthService.startViewing(request));
    }

    /**
     * 批量提交脱敏查看申请，案件查询页的批量脱敏申请调用此接口。
     */
    @PostMapping("/batch-apply")
    public ApiResponse<BatchApplyResponse> batchApply(@RequestBody(required = false) BatchApplyRequest request) {
        return ApiResponse.ok(desensitizationAuthService.batchApply(request));
    }
}
