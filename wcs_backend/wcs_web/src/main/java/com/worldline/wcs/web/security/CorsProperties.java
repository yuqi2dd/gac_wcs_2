package com.worldline.wcs.web.security;

import java.util.Arrays;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * CORS 允许的 Origin 模式（逗号分隔），支持 Spring {@code allowedOriginPatterns} 语法。
 */
@ConfigurationProperties(prefix = "wcs.security.cors")
public class CorsProperties {

    /**
     * 例如：{@code http://localhost:*,https://example.com}。
     * 环境变量：{@code WCS_CORS_ALLOWED_ORIGIN_PATTERNS}。
     */
    private String allowedOriginPatterns = "http://localhost:*,http://127.0.0.1:*";

    public String getAllowedOriginPatterns() {
        return allowedOriginPatterns;
    }

    public void setAllowedOriginPatterns(String allowedOriginPatterns) {
        this.allowedOriginPatterns = allowedOriginPatterns;
    }

    public List<String> resolvedAllowedOriginPatterns() {
        if (allowedOriginPatterns == null || allowedOriginPatterns.isBlank()) {
            return List.of("http://localhost:*", "http://127.0.0.1:*");
        }
        return Arrays.stream(allowedOriginPatterns.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}
