package com.worldline.wcs.web.config;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.web.TraceIds;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * REST 全局异常处理，统一记录带 traceId 的日志并返回一致的错误结构。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(WcsException.class)
    public ResponseEntity<ApiResponse<Void>> handleWcsException(WcsException ex) {
        // 末参传异常本体，供堆栈输出；勿传 getCause()（常为 null，会触发占位符数量告警）
        log.error(
                "业务异常，traceId={}，code={}，message={}",
                MDC.get(TraceIds.MDC_KEY),
                ex.getCode(),
                ex.getMessage(),
                ex);
        return ResponseEntity.badRequest().body(error(HttpStatus.BAD_REQUEST.value(), ex.getMessage()));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class})
    public ResponseEntity<ApiResponse<Void>> handleValidation(Exception ex) {
        log.warn("参数校验异常，traceId={}，message={}", MDC.get(TraceIds.MDC_KEY), ex.getMessage());
        return ResponseEntity.badRequest().body(error(HttpStatus.BAD_REQUEST.value(), "请求参数校验失败"));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthentication(AuthenticationException ex) {
        log.warn("认证异常，traceId={}，message={}", MDC.get(TraceIds.MDC_KEY), ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error(HttpStatus.UNAUTHORIZED.value(), "身份验证失败"));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNoResourceFound(NoResourceFoundException ex) {
        String message = rootCauseMessage(ex);
        log.warn("资源未找到，traceId={}，message={}", MDC.get(TraceIds.MDC_KEY), message);
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(error(HttpStatus.NOT_FOUND.value(), "请求资源不存在：" + message));
    }

    @ExceptionHandler({DataAccessException.class, jakarta.persistence.PersistenceException.class})
    public ResponseEntity<ApiResponse<Void>> handleDatabaseException(Exception ex) {
        String message = rootCauseMessage(ex);
        log.error("数据库异常，traceId={}，message={}", MDC.get(TraceIds.MDC_KEY), message, ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "数据库异常：" + message));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception ex) {
        String message = rootCauseMessage(ex);
        log.error("未预期异常，traceId={}，message={}", MDC.get(TraceIds.MDC_KEY), message, ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "系统内部异常：" + message));
    }

    private ApiResponse<Void> error(int code, String message) {
        return ApiResponse.error(code, message);
    }

    private String rootCauseMessage(Throwable ex) {
        Throwable current = ex;
        while (current.getCause() != null) {
            current = current.getCause();
        }
        String message = current.getMessage();
        if (message == null || message.isBlank()) {
            message = current.getClass().getSimpleName();
        }
        return message;
    }
}
