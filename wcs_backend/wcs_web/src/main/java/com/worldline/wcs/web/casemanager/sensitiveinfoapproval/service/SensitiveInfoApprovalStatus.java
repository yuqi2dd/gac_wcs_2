package com.worldline.wcs.web.casemanager.sensitiveinfoapproval.service;

import java.util.Arrays;
import java.util.List;

/**
 * 敏感信息审批状态枚举，集中维护状态码与页面显示文案。
 */
public enum SensitiveInfoApprovalStatus {
    PENDING("PENDING", "待审批"),
    APPROVED("APPROVED", "审批通过"),
    REJECTED("REJECTED", "拒绝");

    private final String code;
    private final String label;

    SensitiveInfoApprovalStatus(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    /**
     * 按状态码解析枚举；未知值返回 null，由调用方决定是否拒绝。
     */
    public static SensitiveInfoApprovalStatus fromCode(String code) {
        if (code == null) {
            return null;
        }
        return Arrays.stream(values())
                .filter(status -> status.code.equals(code))
                .findFirst()
                .orElse(null);
    }

    /**
     * 把状态码转换为中文展示文案，未知状态回退原始状态码便于排查数据。
     */
    public static String resolveLabel(String code) {
        SensitiveInfoApprovalStatus status = fromCode(code);
        return status == null ? code : status.label;
    }

    /**
     * 返回前端下拉可直接使用的状态选项。
     */
    public static List<Option> toOptions() {
        return Arrays.stream(values())
                .map(status -> new Option(status.code, status.label))
                .toList();
    }

    public record Option(String value, String label) {
    }
}
