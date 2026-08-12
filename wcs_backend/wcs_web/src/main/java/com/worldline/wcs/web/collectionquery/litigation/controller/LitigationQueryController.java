package com.worldline.wcs.web.collectionquery.litigation.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.collectionquery.litigation.dto.LitigationQueryDtos.LitigationQueryOptionsResponse;
import com.worldline.wcs.web.collectionquery.litigation.dto.LitigationQueryDtos.LitigationQueryRequest;
import com.worldline.wcs.web.collectionquery.litigation.dto.LitigationQueryDtos.LitigationQueryResponse;
import com.worldline.wcs.web.collectionquery.litigation.service.LitigationQueryService;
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
 * 诉讼案件查询菜单的 REST 入口。
 */
@RestController
@RequestMapping("/collection-query/litigation-cases")
public class LitigationQueryController {

    private final LitigationQueryService litigationQueryService;

    public LitigationQueryController(LitigationQueryService litigationQueryService) {
        this.litigationQueryService = litigationQueryService;
    }

    /**
     * 分页查询诉讼案件列表。
     *
     * @param request 查询条件、排序和分页参数，允许为空
     * @return 分页结果
     */
    @PostMapping("/query")
    public ApiResponse<LitigationQueryResponse> query(@RequestBody(required = false) LitigationQueryRequest request) {
        return ApiResponse.ok(litigationQueryService.query(request));
    }

    /**
     * 查询页面下拉选项。
     *
     * @return 区域、房产类型、是否、诉讼状态等选项组
     */
    @GetMapping("/options")
    public ApiResponse<LitigationQueryOptionsResponse> options() {
        return ApiResponse.ok(litigationQueryService.options());
    }

    /**
     * 导出当前查询条件命中的诉讼案件列表。
     *
     * @param request 与列表查询相同的筛选条件
     * @return CSV 文件
     */
    @PostMapping("/export")
    public ResponseEntity<byte[]> export(@RequestBody(required = false) LitigationQueryRequest request) {
        byte[] content = litigationQueryService.export(request);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename("litigation-query.csv", StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(content);
    }
}
