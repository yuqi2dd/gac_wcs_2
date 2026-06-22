package com.worldline.wcs.web.context;

import com.worldline.wcs.base.security.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Optional;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 当前请求上下文工具，统一暴露认证用户和岗位请求头。
 */
public final class CurrentRequestContext {

    public static final String USER_ID_HEADER = "X-User-Id";
    public static final String POSITION_ID_HEADER = "X-Position-Id";

    private CurrentRequestContext() {
    }

    public static Optional<String> userId() {
        return UserContext.currentUser()
                .map(principal -> principal.userId().trim())
                .filter(StringUtils::hasText);
    }

    public static Optional<String> positionId() {
        return currentRequest()
                .map(request -> request.getHeader(POSITION_ID_HEADER))
                .filter(StringUtils::hasText)
                .map(String::trim);
    }

    private static Optional<HttpServletRequest> currentRequest() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (!(attributes instanceof ServletRequestAttributes servletRequestAttributes)) {
            return Optional.empty();
        }
        return Optional.of(servletRequestAttributes.getRequest());
    }
}
