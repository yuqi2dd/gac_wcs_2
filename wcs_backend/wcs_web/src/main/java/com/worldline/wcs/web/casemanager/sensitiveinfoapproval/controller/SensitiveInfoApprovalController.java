package com.worldline.wcs.web.casemanager.sensitiveinfoapproval.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.casemanager.sensitiveinfoapproval.dto.SensitiveInfoApprovalDecisionRequest;
import com.worldline.wcs.web.casemanager.sensitiveinfoapproval.dto.SensitiveInfoApprovalDecisionResult;
import com.worldline.wcs.web.casemanager.sensitiveinfoapproval.dto.SensitiveInfoApprovalHistoryFilter;
import com.worldline.wcs.web.casemanager.sensitiveinfoapproval.dto.SensitiveInfoApprovalPendingFilter;
import com.worldline.wcs.web.casemanager.sensitiveinfoapproval.dto.SensitiveInfoApprovalRow;
import com.worldline.wcs.web.casemanager.sensitiveinfoapproval.service.SensitiveInfoApprovalService;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 敏感信息审批接口，提供待审批列表、历史列表和审批提交能力。
 */
@RestController
@RequestMapping("/case-manager/sensitive-info-approval")
public class SensitiveInfoApprovalController {

    private final SensitiveInfoApprovalService sensitiveInfoApprovalService;

    public SensitiveInfoApprovalController(SensitiveInfoApprovalService sensitiveInfoApprovalService) {
        this.sensitiveInfoApprovalService = sensitiveInfoApprovalService;
    }

    /**
     * 查询当前登录岗位可处理的待审批记录。
     *
     * @param request 分页和筛选条件
     * @return 待审批分页数据
     */
    @PostMapping("/pending/query")
    public ApiResponse<PageInfo<SensitiveInfoApprovalRow>> pending(
            @RequestBody(required = false) SearchCommonVO<SensitiveInfoApprovalPendingFilter> request) {
        return ApiResponse.ok(sensitiveInfoApprovalService.queryPending(request));
    }

    /**
     * 查询审批历史记录。
     *
     * @param request 分页和筛选条件
     * @return 审批历史分页数据
     */
    @PostMapping("/history/query")
    public ApiResponse<PageInfo<SensitiveInfoApprovalRow>> history(
            @RequestBody(required = false) SearchCommonVO<SensitiveInfoApprovalHistoryFilter> request) {
        return ApiResponse.ok(sensitiveInfoApprovalService.queryHistory(request));
    }

    /**
     * 提交通过或拒绝审批。
     *
     * @param request 审批 ID 集合、动作和意见
     * @return 批量处理结果
     */
    @PostMapping("/approve")
    public ApiResponse<SensitiveInfoApprovalDecisionResult> approve(
            @RequestBody SensitiveInfoApprovalDecisionRequest request) {
        return ApiResponse.ok(sensitiveInfoApprovalService.approve(request));
    }
}
