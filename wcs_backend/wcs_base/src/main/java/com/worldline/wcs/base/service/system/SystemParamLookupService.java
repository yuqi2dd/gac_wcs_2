package com.worldline.wcs.base.service.system;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.worldline.wcs.base.config.SystemParamCacheProperties;
import com.worldline.wcs.base.jpa.system.SystemParam;
import com.worldline.wcs.base.jpa.system.SystemParamId;
import com.worldline.wcs.base.jpa.system.SystemParamRepository;
import java.time.Duration;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 运行时读取系统参数，替代旧 {@code SysParamHandler} 的查询能力。
 * 默认走带 TTL 的进程内缓存，到期自动失效；不提供手动清理接口，集群下依赖 TTL 实现最终一致。
 */
@Service
public class SystemParamLookupService {

    private final SystemParamRepository systemParamRepository;
    private final SystemParamCacheProperties cacheProperties;
    private final Cache<String, Optional<String>> valueCache;

    public SystemParamLookupService(
            SystemParamRepository systemParamRepository,
            SystemParamCacheProperties cacheProperties) {
        this.systemParamRepository = systemParamRepository;
        this.cacheProperties = cacheProperties;
        this.valueCache = buildCache(cacheProperties);
    }

    /**
     * 读取全局系统参数，等价于 org=ALL 且 taskType=ALL，优先命中缓存。
     */
    @Transactional(readOnly = true)
    public String getParamValue(String paramName) {
        return getParamValue(paramName, SystemParamConstants.TASK_TYPE_ALL, SystemParamConstants.ORG_ALL);
    }

    /**
     * 读取指定 taskType 下的系统参数，org 默认 ALL，优先命中缓存。
     */
    @Transactional(readOnly = true)
    public String getParamValue(String paramName, String taskTypeId) {
        return getParamValue(paramName, taskTypeId, SystemParamConstants.ORG_ALL);
    }

    /**
     * 读取指定 org/taskType 下的系统参数，并按四维组合回退命中有效配置，优先命中缓存。
     */
    @Transactional(readOnly = true)
    public String getParamValue(String paramName, String taskTypeId, String orgId) {
        return findParam(paramName, taskTypeId, orgId)
                .map(SystemParam::getParamValue)
                .orElse(null);
    }

    /**
     * 读取全局系统参数，未配置时返回默认值，优先命中缓存。
     */
    @Transactional(readOnly = true)
    public String getParamValueWithDefault(String paramName, String defaultValue) {
        String value = getParamValue(paramName);
        return value != null ? value : defaultValue;
    }

    /**
     * 直接从数据库读取全局系统参数，绕过缓存。
     */
    @Transactional(readOnly = true)
    public String getParamValueDb(String paramName) {
        return getParamValueDb(paramName, SystemParamConstants.TASK_TYPE_ALL, SystemParamConstants.ORG_ALL);
    }

    /**
     * 直接从数据库读取系统参数，绕过缓存。
     */
    @Transactional(readOnly = true)
    public String getParamValueDb(String paramName, String taskTypeId, String orgId) {
        return findParamFromDb(paramName, taskTypeId, orgId)
                .map(SystemParam::getParamValue)
                .orElse(null);
    }

    /**
     * 直接从数据库读取全局系统参数，未配置时返回默认值，绕过缓存。
     */
    @Transactional(readOnly = true)
    public String getParamValueDbWithDefault(String paramName, String defaultValue) {
        String value = getParamValueDb(paramName);
        return value != null ? value : defaultValue;
    }

    /**
     * 查找有效系统参数实体，供需要 paramDesc 等扩展字段的场景使用，优先命中缓存。
     */
    @Transactional(readOnly = true)
    public Optional<SystemParam> findParam(String paramName, String taskTypeId, String orgId) {
        if (!StringUtils.hasText(paramName)) {
            return Optional.empty();
        }
        String normalizedName = paramName.trim();
        String normalizedOrgId = normalizeScope(orgId);
        String normalizedTaskTypeId = normalizeScope(taskTypeId);
        if (readsFromDatabaseDirectly(normalizedName) || !isCacheEnabled()) {
            return findParamFromDb(normalizedName, normalizedTaskTypeId, normalizedOrgId);
        }
        String cacheKey = buildCacheKey(normalizedOrgId, normalizedTaskTypeId, normalizedName);
        Optional<String> cached = valueCache.getIfPresent(cacheKey);
        if (cached != null) {
            return cached.flatMap(value -> Optional.of(toSystemParam(
                    normalizedOrgId, normalizedTaskTypeId, normalizedName, value)));
        }
        Optional<SystemParam> loaded = findParamFromDb(normalizedName, normalizedTaskTypeId, normalizedOrgId);
        valueCache.put(cacheKey, Optional.ofNullable(loaded.map(SystemParam::getParamValue).orElse(null)));
        return loaded;
    }

    private Optional<SystemParam> findParamFromDb(String paramName, String taskTypeId, String orgId) {
        if (!StringUtils.hasText(paramName)) {
            return Optional.empty();
        }
        var results = systemParamRepository.findValidByNameWithFallback(
                paramName.trim(),
                normalizeScope(orgId),
                normalizeScope(taskTypeId),
                PageRequest.of(0, 1));
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    private boolean isCacheEnabled() {
        return cacheProperties.isEnabled() && valueCache != null;
    }

    private static Cache<String, Optional<String>> buildCache(SystemParamCacheProperties properties) {
        if (!properties.isEnabled()) {
            return null;
        }
        Duration ttl = properties.getTtl() == null ? Duration.ofMinutes(3) : properties.getTtl();
        long maximumSize = properties.getMaximumSize() <= 0 ? 10_000 : properties.getMaximumSize();
        return Caffeine.newBuilder()
                .expireAfterWrite(ttl)
                .maximumSize(maximumSize)
                .build();
    }

    private boolean readsFromDatabaseDirectly(String paramName) {
        return SystemParamConstants.VILDCODE_FLAG.equals(paramName);
    }

    private String buildCacheKey(String orgId, String taskTypeId, String paramName) {
        return orgId + taskTypeId + paramName;
    }

    private SystemParam toSystemParam(String orgId, String taskTypeId, String paramName, String paramValue) {
        SystemParamId id = new SystemParamId();
        id.setOrgId(orgId);
        id.setTaskTypeId(taskTypeId);
        id.setParamName(paramName);
        SystemParam param = new SystemParam();
        param.setId(id);
        param.setParamValue(paramValue);
        param.setIsvalid(SystemParamConstants.ISVALID_YES);
        return param;
    }

    private String normalizeScope(String value) {
        return StringUtils.hasText(value) ? value.trim() : SystemParamConstants.ORG_ALL;
    }
}
