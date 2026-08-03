package com.worldline.wcs.web.outsource.collectionactionimport.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.outsource.collectionactionimport.dto.CollectionActionImportResultDto;
import com.worldline.wcs.web.outsource.collectionactionimport.service.CollectionActionImportService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 外部催收行动导入接口：模板下载与 Excel 导入。
 */
@RestController
@RequestMapping("/outsource/collection-action-import")
public class CollectionActionImportController {

    private final CollectionActionImportService collectionActionImportService;

    public CollectionActionImportController(CollectionActionImportService collectionActionImportService) {
        this.collectionActionImportService = collectionActionImportService;
    }

    /**
     * 下载外包催收行动导入模板。
     *
     * @return Excel 二进制流
     */
    @GetMapping("/template")
    public ResponseEntity<byte[]> downloadTemplate() {
        return collectionActionImportService.downloadTemplate();
    }

    /**
     * 上传并导入外部催收行动记录。
     *
     * @param file 用户选择的 xls/xlsx 文件
     * @return 导入结果文案（成功或失败合同号汇总）
     */
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<CollectionActionImportResultDto> importCollection(
            @RequestParam("file") MultipartFile file) {
        return ApiResponse.ok(collectionActionImportService.importCollection(file));
    }
}
