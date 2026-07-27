package com.worldline.wcs.web.rulemanager.approve.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.rulemanager.approve.service.RuleApproveService;
import com.worldline.wcs.web.rulemanager.common.dto.DecisionTableDto;
import com.worldline.wcs.web.rulemanager.common.dto.RuleScriptDto;
import com.worldline.wcs.web.rulemanager.common.dto.RuleSetDetailDto;
import com.worldline.wcs.web.rulemanager.common.dto.RuleSetTypeListItemDto;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 规则审批与发布 API。 */
@RestController
@RequestMapping("/rule-manager/rule-approve")
public class RuleApproveController {

    private final RuleApproveService ruleApproveService;

    public RuleApproveController(RuleApproveService ruleApproveService) {
        this.ruleApproveService = ruleApproveService;
    }

    @GetMapping("/list")
    public ApiResponse<List<RuleSetTypeListItemDto>> list() {
        return ApiResponse.ok(ruleApproveService.list());
    }

    @GetMapping("/detail")
    public ApiResponse<RuleSetDetailDto> detail(@RequestParam("ruleType") String ruleType) {
        return ApiResponse.ok(ruleApproveService.detail(ruleType));
    }

    @GetMapping("/table")
    public ApiResponse<DecisionTableDto> table(
            @RequestParam("ruleType") String ruleType, @RequestParam("tableKey") String tableKey) {
        return ApiResponse.ok(ruleApproveService.table(ruleType, tableKey));
    }

    @GetMapping("/script")
    public ApiResponse<RuleScriptDto> script(@RequestParam("ruleType") String ruleType) {
        return ApiResponse.ok(ruleApproveService.script(ruleType));
    }

    @PostMapping("/approve")
    public ApiResponse<Void> approve(@RequestBody Map<String, String> body) {
        ruleApproveService.approve(body.get("ruleType"));
        return ApiResponse.ok();
    }

    @PostMapping("/reject")
    public ApiResponse<Void> reject(@RequestBody Map<String, String> body) {
        ruleApproveService.reject(body.get("ruleType"));
        return ApiResponse.ok();
    }
}
