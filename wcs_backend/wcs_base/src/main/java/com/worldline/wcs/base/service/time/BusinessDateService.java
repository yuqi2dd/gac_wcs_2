package com.worldline.wcs.base.service.time;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * 统一提供后端业务时间访问入口，避免继续扩展通用静态日期工具类。
 */
public interface BusinessDateService {

    /**
     * 返回当前系统时区下的业务日期。
     */
    LocalDate currentDate();

    /**
     * 返回当前系统时区下的业务日期时间。
     */
    LocalDateTime currentDateTime();

    /**
     * 返回当前时间戳。
     */
    Instant currentInstant();

    /**
     * 返回当前业务时间使用的时区。
     */
    ZoneId zoneId();
}
