package com.worldline.wcs.web.logging;

import com.worldline.wcs.base.security.UserContext;
import com.worldline.wcs.base.web.TraceIds;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 交易日志过滤器，为每个请求补齐追踪号并记录用户、接口、状态码和耗时。
 */
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class TransactionLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger("WCS_TRANSACTION");

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String traceId = traceId(request);
        long start = System.currentTimeMillis();
        MDC.put(TraceIds.MDC_KEY, traceId);
        response.setHeader(TraceIds.HEADER, traceId);
        try {
            filterChain.doFilter(request, response);
        } finally {
            long elapsedMs = System.currentTimeMillis() - start;
            log.info(
                    "user={} method={} uri={} query={} params={} status={} elapsedMs={}",
                    UserContext.currentUserIdOrSystem(),
                    request.getMethod(),
                    request.getRequestURI(),
                    request.getQueryString(),
                    String.join(",", Collections.list(request.getParameterNames())),
                    response.getStatus(),
                    elapsedMs);
            MDC.remove(TraceIds.MDC_KEY);
        }
    }

    private String traceId(HttpServletRequest request) {
        String header = request.getHeader(TraceIds.HEADER);
        return StringUtils.hasText(header) ? header : TraceIds.newTraceId();
    }
}
