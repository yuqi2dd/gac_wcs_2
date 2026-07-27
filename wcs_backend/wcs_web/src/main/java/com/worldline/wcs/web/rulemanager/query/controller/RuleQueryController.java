package com.worldline.wcs.web.rulemanager.query.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.rulemanager.common.dto.DecisionTableDto;
import com.worldline.wcs.web.rulemanager.common.dto.RuleSetDetailDto;
import com.worldline.wcs.web.rulemanager.common.dto.RuleSetTypeListItemDto;
import com.worldline.wcs.web.rulemanager.query.service.RuleQueryService;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 规则查询 API：列表 / 详情 / 决策表 / 导出。 */
@RestController
@RequestMapping("/rule-manager/rule-query")
public class RuleQueryController {

    private final RuleQueryService ruleQueryService;

    public RuleQueryController(RuleQueryService ruleQueryService) {
        this.ruleQueryService = ruleQueryService;
    }

    @GetMapping("/list")
    public ApiResponse<List<RuleSetTypeListItemDto>> list() {
        return ApiResponse.ok(ruleQueryService.list());
    }

    @GetMapping("/detail")
    public ApiResponse<RuleSetDetailDto> detail(@RequestParam("ruleType") String ruleType) {
        return ApiResponse.ok(ruleQueryService.detail(ruleType));
    }

    @GetMapping("/table")
    public ApiResponse<DecisionTableDto> table(
            @RequestParam("ruleType") String ruleType, @RequestParam("tableKey") String tableKey) {
        return ApiResponse.ok(ruleQueryService.table(ruleType, tableKey));
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(@RequestParam("ruleType") String ruleType) {
        byte[] body = ruleQueryService.export(ruleType);
        String fileName = ruleQueryService.exportFileName(ruleType);
        String encoded = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encoded)
                .contentType(MediaType.parseMediaType("application/vnd.ms-excel"))
                .body(body);
    }
}
