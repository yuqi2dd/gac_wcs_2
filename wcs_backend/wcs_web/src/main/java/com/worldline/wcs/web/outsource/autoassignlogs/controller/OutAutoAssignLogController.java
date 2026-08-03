package com.worldline.wcs.web.outsource.autoassignlogs.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.outsource.autoassignlogs.dto.OutAutoAssignLogDefaultsDto;
import com.worldline.wcs.web.outsource.autoassignlogs.dto.OutAutoAssignLogFilterDto;
import com.worldline.wcs.web.outsource.autoassignlogs.dto.OutAutoAssignLogRowDto;
import com.worldline.wcs.web.outsource.autoassignlogs.service.OutAutoAssignLogService;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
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
 * 外包自动派案记录 REST 入口。
 * 提供默认查询条件、分页查询和 Excel 导出。
 */
@RestController
@RequestMapping("/outsource/auto-assign-logs")
public class OutAutoAssignLogController {

    private final OutAutoAssignLogService outAutoAssignLogService;

    public OutAutoAssignLogController(OutAutoAssignLogService outAutoAssignLogService) {
        this.outAutoAssignLogService = outAutoAssignLogService;
    }

    /**
     * 获取页面默认派案日期区间。
     *
     * @return 开始/结束日期（yyyy-MM-dd）
     */
    @GetMapping("/defaults")
    public ApiResponse<OutAutoAssignLogDefaultsDto> defaults() {
        return ApiResponse.ok(outAutoAssignLogService.defaults());
    }

    /**
     * 分页查询外包自动派案记录。
     *
     * @param request 分页与过滤条件
     * @return 列表分页数据
     */
    @PostMapping("/query")
    public ApiResponse<PageInfo<OutAutoAssignLogRowDto>> query(
            @RequestBody(required = false) SearchCommonVO<OutAutoAssignLogFilterDto> request) {
        return ApiResponse.ok(outAutoAssignLogService.query(request));
    }

    /**
     * 导出当前过滤条件下的派案记录 Excel。
     *
     * @param filters 与查询一致的过滤条件
     * @return .xls 文件流
     */
    @PostMapping("/export")
    public ResponseEntity<byte[]> export(@RequestBody(required = false) OutAutoAssignLogFilterDto filters) {
        byte[] content = outAutoAssignLogService.export(filters);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename("派案记录.xls", StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.parseMediaType("application/vnd.ms-excel"))
                .body(content);
    }
}
