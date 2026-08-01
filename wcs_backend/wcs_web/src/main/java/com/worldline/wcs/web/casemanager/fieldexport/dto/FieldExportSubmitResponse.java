package com.worldline.wcs.web.casemanager.fieldexport.dto;

/**
 * 实地文书导出结果：返回文件名与相对路径供前端下载。
 */
public record FieldExportSubmitResponse(String fileName, String relativePath) {}
