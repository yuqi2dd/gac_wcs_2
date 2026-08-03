package com.worldline.wcs.web.outsource.collectionactionimport.dto;

/**
 * 外部催收行动导入结果。
 *
 * @param success 是否全部成功（无失败合同号）
 * @param message 页面展示文案：成功提示，或「以下合同号行动记录导入失败…」+ 失败合同号列表
 */
public record CollectionActionImportResultDto(boolean success, String message) {
}
