package com.worldline.wcs.base.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import org.junit.jupiter.api.Test;

class WcsDatesTest {

    @Test
    void formatDateTimeFormatsDate() {
        Date date = Date.from(
                LocalDateTime.of(2024, 6, 22, 15, 30, 45).atZone(ZoneId.systemDefault()).toInstant());
        assertThat(WcsDates.formatDateTime(date)).isEqualTo("2024-06-22 15:30:45");
    }

    @Test
    void formatObjectHandlesTimestampAndNull() {
        Timestamp timestamp = Timestamp.valueOf(LocalDateTime.of(2024, 1, 2, 3, 4, 5));
        assertThat(WcsDates.formatObject(timestamp)).isEqualTo("2024-01-02 03:04:05");
        assertThat(WcsDates.formatObject(null)).isNull();
        assertThat(WcsDates.formatObject("raw")).isEqualTo("raw");
    }
}
