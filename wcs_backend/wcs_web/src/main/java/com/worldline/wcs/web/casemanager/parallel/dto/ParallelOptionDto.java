package com.worldline.wcs.web.casemanager.parallel.dto;

/**
 * 并行催收下拉候选项。
 * assignMethod 仅任务队列使用：USER 需选处理人，GROUP 可不选。
 */
public record ParallelOptionDto(
        String value,
        String label,
        String labelEn,
        String assignMethod) {

    public ParallelOptionDto(String value, String label, String labelEn) {
        this(value, label, labelEn, null);
    }
}
