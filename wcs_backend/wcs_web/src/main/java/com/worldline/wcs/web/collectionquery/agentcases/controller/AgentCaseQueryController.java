package com.worldline.wcs.web.collectionquery.agentcases.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.collectionquery.agentcases.dto.AgentCaseQueryDtos.AgentCaseQueryOptionsResponse;
import com.worldline.wcs.web.collectionquery.agentcases.dto.AgentCaseQueryDtos.AgentCaseQueryRequest;
import com.worldline.wcs.web.collectionquery.agentcases.dto.AgentCaseQueryDtos.AgentCaseQueryResponse;
import com.worldline.wcs.web.collectionquery.agentcases.service.AgentCaseQueryService;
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
 * 外包查询菜单的 REST 入口。
 */
@RestController
@RequestMapping("/collection-query/agent-cases")
public class AgentCaseQueryController {

    private final AgentCaseQueryService agentCaseQueryService;

    public AgentCaseQueryController(AgentCaseQueryService agentCaseQueryService) {
        this.agentCaseQueryService = agentCaseQueryService;
    }

    /**
     * 分页查询外包案件列表。
     */
    @PostMapping("/query")
    public ApiResponse<AgentCaseQueryResponse> query(@RequestBody(required = false) AgentCaseQueryRequest request) {
        return ApiResponse.ok(agentCaseQueryService.query(request));
    }

    /**
     * 查询页面下拉选项。
     */
    @GetMapping("/options")
    public ApiResponse<AgentCaseQueryOptionsResponse> options() {
        return ApiResponse.ok(agentCaseQueryService.options());
    }

    /**
     * 导出当前查询条件命中的外包案件列表。
     */
    @PostMapping("/export")
    public ResponseEntity<byte[]> export(@RequestBody(required = false) AgentCaseQueryRequest request) {
        byte[] content = agentCaseQueryService.export(request);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename("agent-case-query.csv", StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(content);
    }
}
