package com.worldline.wcs.base.service.time;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;

class SystemBusinessDateServiceTest {

    @Test
    void shouldReturnValuesFromInjectedClock() {
        ZoneId zoneId = ZoneId.of("Asia/Shanghai");
        Instant instant = Instant.parse("2026-06-19T08:15:30Z");
        BusinessDateService service = new SystemBusinessDateService(Clock.fixed(instant, zoneId));

        assertThat(service.currentInstant()).isEqualTo(instant);
        assertThat(service.zoneId()).isEqualTo(zoneId);
        assertThat(service.currentDate()).isEqualTo(LocalDate.of(2026, 6, 19));
        assertThat(service.currentDateTime()).isEqualTo(LocalDateTime.of(2026, 6, 19, 16, 15, 30));
    }
}
