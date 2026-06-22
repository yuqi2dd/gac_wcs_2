package com.worldline.wcs.base.util;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;

/**
 * 通用日期格式化工具。
 */
public final class WcsDates {

    public static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.ROOT);

    private WcsDates() {
    }

    public static String formatDateTime(Date value) {
        return formatDateTime(value, DATE_TIME);
    }

    public static String formatDateTime(Date value, DateTimeFormatter formatter) {
        if (value == null || formatter == null) {
            return null;
        }
        return formatter.format(
                Instant.ofEpochMilli(value.getTime()).atZone(ZoneId.systemDefault()).toLocalDateTime());
    }

    public static String formatObject(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Date date) {
            return formatDateTime(date);
        }
        if (value instanceof Timestamp timestamp) {
            return formatDateTime(new Date(timestamp.getTime()));
        }
        return String.valueOf(value);
    }
}
