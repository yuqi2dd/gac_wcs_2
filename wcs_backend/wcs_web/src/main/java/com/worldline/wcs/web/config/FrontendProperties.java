package com.worldline.wcs.web.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 外置前端静态目录（不打进 JAR）。部署时设置 {@code WCS_FRONTEND_DIR}，例如 {@code /home/wcs/wcs-frontend}。
 */
@ConfigurationProperties(prefix = "wcs.frontend")
public record FrontendProperties(String dir) {

    public FrontendProperties {
        dir = dir == null ? "" : dir.trim();
    }

    public boolean isConfigured() {
        return !dir.isEmpty();
    }
}
