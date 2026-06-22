package com.worldline.wcs.base.util;

import com.worldline.wcs.base.model.WcsException;
import org.springframework.util.StringUtils;

/**
 * 通用参数校验工具。
 */
public final class WcsValidation {

    private WcsValidation() {
    }

    /**
     * 要求文本非空，返回 trim 后的值；否则抛出带业务错误码的 {@link WcsException}。
     */
    public static String requireText(String value, String errorCode, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException(errorCode, message);
        }
        return value.trim();
    }
}
