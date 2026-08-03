package com.worldline.wcs.web.outsource.caseexport;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.outsource.caseexport.CaseExportDtos.CaseExportExportRequest;
import com.worldline.wcs.web.outsource.caseexport.CaseExportDtos.CaseExportQueryRequest;
import com.worldline.wcs.web.outsource.caseexport.CaseExportDtos.CaseExportQueryResponse;
import com.worldline.wcs.web.outsource.caseexport.CaseExportDtos.InitResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 外包案件导出 REST 入口。
 * 提供初始化下拉、分页查询与 Excel 导出。
 */
@RestController
@RequestMapping("/outsource/case-export")
public class CaseExportController {

    private final CaseExportService caseExportService;

    public CaseExportController(CaseExportService caseExportService) {
        this.caseExportService = caseExportService;
    }

    /**
     * 查询页初始化：外包公司、任务队列、可管区域与当前用户岗位。
     */
    @GetMapping("/init")
    public ApiResponse<InitResponse> init() {
        return ApiResponse.ok(caseExportService.init());
    }

    /**
     * 分页查询可导出外包案件。
     */
    @PostMapping("/query")
    public ApiResponse<CaseExportQueryResponse> query(
            @RequestBody(required = false) CaseExportQueryRequest request) {
        return ApiResponse.ok(caseExportService.query(request));
    }

    /**
     * 导出选中或全量筛选结果为 case_export.xls。
     */
    @PostMapping("/export")
    public ResponseEntity<byte[]> export(@RequestBody(required = false) CaseExportExportRequest request) {
        return caseExportService.export(request);
    }
}
