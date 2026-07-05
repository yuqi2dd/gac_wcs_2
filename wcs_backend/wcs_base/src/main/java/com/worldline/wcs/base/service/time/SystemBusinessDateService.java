package com.worldline.wcs.base.service.time;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.worldline.wcs.base.config.BusinessDateCacheProperties;
import com.worldline.wcs.base.jpa.legacyframe.CutOver;
import com.worldline.wcs.base.jpa.legacyframe.CutOverRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 基于 {@code SM_CUTOVER} 与系统时钟提供业务日期能力，替代旧 {@code DateUtils} 核心读法。
 */
@Service
public class SystemBusinessDateService {

    private final CutOverRepository cutOverRepository;
    private final BusinessDateCacheProperties cacheProperties;
    private final Clock clock;
    private final Cache<String, Optional<CutOver>> cutOverCache;

    @Autowired
    public SystemBusinessDateService(
            CutOverRepository cutOverRepository,
            BusinessDateCacheProperties cacheProperties) {
        this(cutOverRepository, cacheProperties, Clock.systemDefaultZone());
    }

    /** 供单测注入固定时钟，生产环境勿直接使用。 */
    SystemBusinessDateService(
            CutOverRepository cutOverRepository,
            BusinessDateCacheProperties cacheProperties,
            Clock clock) {
        this.cutOverRepository = cutOverRepository;
        this.cacheProperties = cacheProperties;
        this.clock = clock;
        this.cutOverCache = buildCache(cacheProperties);
    }

    /**
     * 返回当前系统时区下的系统日期。
     */
    public LocalDate currentDate() {
        return LocalDate.now(clock);
    }

    /**
     * 返回当前系统时区下的系统日期时间。
     */
    public LocalDateTime currentDateTime() {
        return LocalDateTime.now(clock);
    }

    /**
     * 返回当前时间戳。
     */
    public Instant currentInstant() {
        return clock.instant();
    }

    /**
     * 返回当前使用的时区。
     */
    public ZoneId zoneId() {
        return clock.getZone();
    }

    /**
     * 返回默认案件类型（0001）的当前业务日期。
     */
    public LocalDate businessDate() {
        return businessDate(BusinessDateConstants.CASE_TYPE_ONE);
    }

    /**
     * 返回指定案件类型的当前业务日期，数据来自 {@code SM_CUTOVER.CURR_DATE}。
     * 若日切记录不存在，则回退为系统日期。
     */
    public LocalDate businessDate(String caseTypeId) {
        CutOver cutOver = loadCutOver(caseTypeId);
        return valueOrFallback(cutOver == null ? null : cutOver.getCurrDate(), currentDate());
    }

    /**
     * 返回指定案件类型的下一业务日期，数据来自 {@code SM_CUTOVER.NEXT_DATE}。
     */
    public LocalDate nextBusinessDate(String caseTypeId) {
        CutOver cutOver = loadCutOver(caseTypeId);
        return valueOrFallback(cutOver == null ? null : cutOver.getNextDate(), null);
    }

    /**
     * 返回指定案件类型的上一业务日期，数据来自 {@code SM_CUTOVER.PRE_DATE}。
     */
    public LocalDate previousBusinessDate(String caseTypeId) {
        CutOver cutOver = loadCutOver(caseTypeId);
        return valueOrFallback(cutOver == null ? null : cutOver.getPreDate(), null);
    }

    /**
     * 返回业务日期与系统时分秒的组合值，对应旧 {@code DateUtils.getBusinessTimestamp}。
     */
    public LocalDateTime businessDateTime(String caseTypeId) {
        LocalDate businessDate = businessDate(caseTypeId);
        LocalTime systemTime = LocalTime.now(clock);
        return LocalDateTime.of(businessDate, systemTime);
    }

    /**
     * 按指定格式返回业务日期字符串；pattern 为空时使用 {@code yyyy-MM-dd}。
     */
    public String formatBusinessDate(String pattern, String caseTypeId) {
        String resolvedPattern = StringUtils.hasText(pattern)
                ? pattern.trim()
                : BusinessDateConstants.DATE_PATTERN;
        return DateTimeFormatter.ofPattern(resolvedPattern).format(businessDate(caseTypeId));
    }

    private CutOver loadCutOver(String caseTypeId) {
        String normalizedCaseTypeId = normalizeCaseTypeId(caseTypeId);
        if (!isCacheEnabled()) {
            return cutOverRepository.findById(normalizedCaseTypeId).orElse(null);
        }
        return cutOverCache.get(normalizedCaseTypeId, this::findCutOver).orElse(null);
    }

    private Optional<CutOver> findCutOver(String caseTypeId) {
        return cutOverRepository.findById(caseTypeId);
    }

    private LocalDate valueOrFallback(LocalDate value, LocalDate fallback) {
        return value != null ? value : fallback;
    }

    private String normalizeCaseTypeId(String caseTypeId) {
        return StringUtils.hasText(caseTypeId) ? caseTypeId.trim() : BusinessDateConstants.CASE_TYPE_ONE;
    }

    private boolean isCacheEnabled() {
        return cacheProperties.isEnabled() && cutOverCache != null;
    }

    private static Cache<String, Optional<CutOver>> buildCache(BusinessDateCacheProperties properties) {
        if (!properties.isEnabled()) {
            return null;
        }
        var builder = Caffeine.newBuilder();
        if (properties.getTtl() != null) {
            builder.expireAfterWrite(properties.getTtl());
        }
        long maximumSize = properties.getMaximumSize() <= 0 ? 100 : properties.getMaximumSize();
        builder.maximumSize(maximumSize);
        return builder.build();
    }
}
