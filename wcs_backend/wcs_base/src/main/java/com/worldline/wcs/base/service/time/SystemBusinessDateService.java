package com.worldline.wcs.base.service.time;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.stereotype.Service;

/**
 * 基于系统时钟提供默认业务时间能力。
 */
@Service
public class SystemBusinessDateService implements BusinessDateService {

    private final Clock clock;

    public SystemBusinessDateService() {
        this(Clock.systemDefaultZone());
    }

    SystemBusinessDateService(Clock clock) {
        this.clock = clock;
    }

    @Override
    public LocalDate currentDate() {
        return LocalDate.now(clock);
    }

    @Override
    public LocalDateTime currentDateTime() {
        return LocalDateTime.now(clock);
    }

    @Override
    public Instant currentInstant() {
        return clock.instant();
    }

    @Override
    public ZoneId zoneId() {
        return clock.getZone();
    }
}
