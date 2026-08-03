package com.worldline.wcs.web.outsource.casedefer.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.ApplyRequest;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.ApplyResponse;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.CheckResponse;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.OptionsResponse;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.PreApplyResponse;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.QueryRequest;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.QueryResponse;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.SelectionRequest;
import com.worldline.wcs.web.outsource.casedefer.service.CaseDeferService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 外包延案菜单 REST 入口。
 */
@RestController
@RequestMapping("/outsource/case-defer")
public class CaseDeferController {

    private final CaseDeferService caseDeferService;

    public CaseDeferController(CaseDeferService caseDeferService) {
        this.caseDeferService = caseDeferService;
    }

    /** 查询页初始化选项。 */
    @GetMapping("/options")
    public ApiResponse<OptionsResponse> options() {
        return ApiResponse.ok(caseDeferService.options());
    }

    /** 分页查询可延案外包案件。 */
    @PostMapping("/query")
    public ApiResponse<QueryResponse> query(@RequestBody(required = false) QueryRequest request) {
        return ApiResponse.ok(caseDeferService.query(request));
    }

    /** 延案申请前校验（合同有效期与选择完整性）。 */
    @PostMapping("/check")
    public ApiResponse<CheckResponse> check(@RequestBody SelectionRequest request) {
        return ApiResponse.ok(caseDeferService.check(request));
    }

    /** 打开申请弹窗，返回复核人列表。 */
    @PostMapping("/pre-apply")
    public ApiResponse<PreApplyResponse> preApply(@RequestBody SelectionRequest request) {
        return ApiResponse.ok(caseDeferService.preApply(request));
    }

    /** 提交延案审批申请。 */
    @PostMapping("/apply")
    public ApiResponse<ApplyResponse> apply(@RequestBody ApplyRequest request) {
        return ApiResponse.ok(caseDeferService.apply(request));
    }
}
