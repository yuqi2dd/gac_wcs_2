package com.worldline.wcs.base.model;

import com.worldline.wcs.base.web.TraceIds;
import java.time.Instant;
import org.slf4j.MDC;

public record ApiResponse<T>(
        boolean success,
        int code,
        String message,
        T data,
        String traceId,
        Instant timestamp) {

    public static <T> ApiResponse<T> ok(T data) {
        return ok(data, currentTraceId());
    }

    public static ApiResponse<Void> ok() {
        return ok(null, currentTraceId());
    }

    public static <T> ApiResponse<T> ok(T data, String traceId) {
        return new ApiResponse<>(true, 200, "OK", data, traceId, Instant.now());
    }

    public static <T> ApiResponse<T> error(int code, String message) {
        return error(code, message, currentTraceId());
    }

    public static <T> ApiResponse<T> error(int code, String message, String traceId) {
        return new ApiResponse<>(false, code, message, null, traceId, Instant.now());
    }

    private static String currentTraceId() {
        return MDC.get(TraceIds.MDC_KEY);
    }
}
