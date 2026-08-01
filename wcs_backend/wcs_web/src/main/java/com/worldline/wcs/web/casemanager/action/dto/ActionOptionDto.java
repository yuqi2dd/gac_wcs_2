package com.worldline.wcs.web.casemanager.action.dto;

/**
 * 催收行动下拉选项（行动代码 / 联系人 / 联系方式）。
 */
public record ActionOptionDto(
        String value,
        String label,
        String ptpFlag,
        Integer appointDay) {
}
