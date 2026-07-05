package com.worldline.wcs.base.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 业务日切表本地缓存配置，对应旧 {@code DateUtils} 约 60 秒的 cutOver 缓存间隔。
 */
@ConfigurationProperties(prefix = "wcs.business-date.cache")
public class BusinessDateCacheProperties {

    private boolean enabled = true;
    private Duration ttl = Duration.ofSeconds(60);
    private long maximumSize = 100;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Duration getTtl() {
        return ttl;
    }

    public void setTtl(Duration ttl) {
        this.ttl = ttl;
    }

    public long getMaximumSize() {
        return maximumSize;
    }

    public void setMaximumSize(long maximumSize) {
        this.maximumSize = maximumSize;
    }
}
