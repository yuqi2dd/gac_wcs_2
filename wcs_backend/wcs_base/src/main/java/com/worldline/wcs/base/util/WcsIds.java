package com.worldline.wcs.base.util;

import java.util.UUID;

/**
 * 通用主键生成工具。
 */
public final class WcsIds {

    private WcsIds() {
    }

    /**
     * 生成与旧系统 uuid.hex 一致的无横线 32 位 UUID。
     */
    public static String newUuidHex() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
