package com.worldline.wcs.web.collectionquery.contracts.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.collectionquery.contracts.dto.ContractQueryDtos.ContractDetailResponse;
import com.worldline.wcs.web.collectionquery.contracts.dto.ContractQueryDtos.ContractQueryOptionsResponse;
import com.worldline.wcs.web.collectionquery.contracts.dto.ContractQueryDtos.ContractQueryRequest;
import com.worldline.wcs.web.collectionquery.contracts.dto.ContractQueryDtos.ContractQueryResponse;
import com.worldline.wcs.web.collectionquery.contracts.service.ContractQueryService;
import java.nio.charset.StandardCharsets;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 合同查询菜单的 REST 入口。
 */
@RestController
@RequestMapping("/collection-query/contracts")
public class ContractQueryController {

    private final ContractQueryService contractQueryService;

    public ContractQueryController(ContractQueryService contractQueryService) {
        this.contractQueryService = contractQueryService;
    }

    /**
     * 分页查询合同列表。
     */
    @PostMapping("/query")
    public ApiResponse<ContractQueryResponse> query(@RequestBody(required = false) ContractQueryRequest request) {
        return ApiResponse.ok(contractQueryService.query(request));
    }

    /**
     * 查询页面下拉项。
     */
    @GetMapping("/options")
    public ApiResponse<ContractQueryOptionsResponse> options() {
        return ApiResponse.ok(contractQueryService.options());
    }

    /**
     * 按当前查询条件导出合同列表。
     */
    @PostMapping("/export")
    public ResponseEntity<byte[]> export(@RequestBody(required = false) ContractQueryRequest request) {
        byte[] content = contractQueryService.export(request);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename("contract-query.csv", StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(content);
    }

    /**
     * 查询合同详情与还款账号信息。
     */
    @GetMapping("/detail/{contractId}")
    public ApiResponse<ContractDetailResponse> detail(@PathVariable("contractId") Long contractId) {
        return ApiResponse.ok(contractQueryService.detail(contractId));
    }
}
