package com.worldline.wcs.web.collectionquery.cases.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.collectionquery.cases.dto.CaseQueryDtos.CaseQueryOptionsResponse;
import com.worldline.wcs.web.collectionquery.cases.dto.CaseQueryDtos.CaseQueryRequest;
import com.worldline.wcs.web.collectionquery.cases.dto.CaseQueryDtos.CaseQueryResponse;
import com.worldline.wcs.web.collectionquery.cases.dto.CaseQueryDtos.CaseRestoreRequest;
import com.worldline.wcs.web.collectionquery.cases.dto.CaseQueryDtos.CaseRestoreResponse;
import com.worldline.wcs.web.collectionquery.cases.service.CaseQueryService;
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
 * 催收案件查询菜单的 REST 入口。
 */
@RestController
@RequestMapping("/collection-query/cases")
public class CaseQueryController {

    private final CaseQueryService caseQueryService;

    public CaseQueryController(CaseQueryService caseQueryService) {
        this.caseQueryService = caseQueryService;
    }

    /**
     * 分页查询催收案件列表。
     */
    @PostMapping("/query")
    public ApiResponse<CaseQueryResponse> query(@RequestBody(required = false) CaseQueryRequest request) {
        return ApiResponse.ok(caseQueryService.query(request));
    }

    /**
     * 查询页面下拉选项。
     */
    @GetMapping("/options")
    public ApiResponse<CaseQueryOptionsResponse> options() {
        return ApiResponse.ok(caseQueryService.options());
    }

    /**
     * 导出当前查询条件命中的案件列表。
     */
    @PostMapping("/export")
    public ResponseEntity<byte[]> export(@RequestBody(required = false) CaseQueryRequest request) {
        byte[] content = caseQueryService.export(request);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename("collection-case-query.csv", StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(content);
    }

    /**
     * 发起归档案件恢复请求。
     */
    @PostMapping("/restore")
    public ApiResponse<CaseRestoreResponse> restore(@RequestBody CaseRestoreRequest request) {
        return ApiResponse.ok(caseQueryService.restore(request));
    }

}
