package com.worldline.wcs.web.casemanager.fieldexport.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.casemanager.fieldexport.dto.FieldExportOptionsResponse;
import com.worldline.wcs.web.casemanager.fieldexport.dto.FieldExportRequest;
import com.worldline.wcs.web.casemanager.fieldexport.dto.FieldExportSubmitResponse;
import com.worldline.wcs.web.casemanager.fieldexport.service.FieldExportService;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 任务详情功能操作「实地文书导出」接口。
 */
@RestController
@RequestMapping("/case-manager/collection-tasks")
public class FieldExportController {

    private final FieldExportService fieldExportService;

    public FieldExportController(FieldExportService fieldExportService) {
        this.fieldExportService = fieldExportService;
    }

    /** 导出弹窗候选项（对齐旧 FieldExport.DocList）。 */
    @GetMapping("/{taskId}/field-export-options")
    public ApiResponse<FieldExportOptionsResponse> fieldExportOptions(@PathVariable("taskId") String taskId) {
        return ApiResponse.ok(fieldExportService.fieldExportOptions(taskId));
    }

    /** 生成实地文书（对齐旧 FieldExport.ExportDoc）。 */
    @PostMapping("/{taskId}/field-export")
    public ApiResponse<FieldExportSubmitResponse> fieldExport(
            @PathVariable("taskId") String taskId, @RequestBody FieldExportRequest request) {
        return ApiResponse.ok(fieldExportService.export(taskId, request));
    }

    /** 下载已生成实地文书（仅允许 output-path 下相对路径）。 */
    @GetMapping("/{taskId}/field-export/download")
    public ResponseEntity<Resource> downloadFieldExport(
            @PathVariable("taskId") String taskId, @RequestParam("file") String file) {
        return fieldExportService.download(taskId, file);
    }
}
