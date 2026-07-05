package com.worldline.wcs.base.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 系统参数本地缓存配置。集群部署下 TTL 用于在各节点间实现最终一致。
 */
@ConfigurationProperties(prefix = "wcs.system-param.cache")
public class SystemParamCacheProperties {

    /** 是否启用本地缓存；关闭后 getParamValue 与 getParamValueDb 行为一致。 */
    private boolean enabled = true;

    /** 缓存写入后的存活时间，到期自动失效并重新读库。 */
    private Duration ttl = Duration.ofMinutes(3);

    /** 单节点最多缓存的 lookup key 数量。 */
    private long maximumSize = 10_000;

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
