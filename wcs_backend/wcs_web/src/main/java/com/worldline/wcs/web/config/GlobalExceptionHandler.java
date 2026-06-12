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

/**
 * REST 寮傚父澶勭悊鍣紝灏嗕笟鍔°€佽璇併€佹牎楠屽拰鏁版嵁搴撳紓甯歌浆鎹负缁熶竴鍝嶅簲缁撴瀯銆? */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(WcsException.class)
    public ResponseEntity<ApiResponse<Void>> handleWcsException(WcsException ex) {
        log.warn("Business exception, traceId={}, code={}, message={}", MDC.get(TraceIds.MDC_KEY), ex.getCode(), ex.getMessage());
        return ResponseEntity.badRequest().body(error(HttpStatus.BAD_REQUEST.value(), ex.getMessage()));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class})
    public ResponseEntity<ApiResponse<Void>> handleValidation(Exception ex) {
        log.warn("Validation exception, traceId={}, message={}", MDC.get(TraceIds.MDC_KEY), ex.getMessage());
        return ResponseEntity.badRequest().body(error(HttpStatus.BAD_REQUEST.value(), "request validation failed"));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthentication(AuthenticationException ex) {
        log.warn("Authentication exception, traceId={}, message={}", MDC.get(TraceIds.MDC_KEY), ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error(HttpStatus.UNAUTHORIZED.value(), "authentication failed"));
    }

    @ExceptionHandler({DataAccessException.class, jakarta.persistence.PersistenceException.class})
    public ResponseEntity<ApiResponse<Void>> handleDatabaseException(Exception ex) {
        String message = rootCauseMessage(ex);
        log.error("Database exception, traceId={}, message={}", MDC.get(TraceIds.MDC_KEY), message, ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "database error: " + message));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception ex) {
        String message = rootCauseMessage(ex);
        log.error("Unexpected exception, traceId={}, message={}", MDC.get(TraceIds.MDC_KEY), message, ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "internal server error: " + message));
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
