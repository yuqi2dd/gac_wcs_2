package com.worldline.wcs.base.util;

import org.springframework.util.StringUtils;

/**
 * 通用字符串处理工具。
 */
public final class WcsStrings {

    private WcsStrings() {
    }

    public static String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    public static String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }

    public static String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    public static String asString(Object primary, Object fallback) {
        Object value = primary != null ? primary : fallback;
        return value == null ? null : String.valueOf(value);
    }
}
