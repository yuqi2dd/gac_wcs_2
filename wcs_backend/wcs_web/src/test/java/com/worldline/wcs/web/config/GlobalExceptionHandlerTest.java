package com.worldline.wcs.web.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.web.TraceIds;
import jakarta.validation.ConstraintViolationException;
import java.util.Collections;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.MDC;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;

@ExtendWith(OutputCaptureExtension.class)
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    void handleWcsExceptionReturnsChineseMessageAndLogsCode(CapturedOutput output) {
        MDC.put(TraceIds.MDC_KEY, "trace-001");

        ResponseEntity<ApiResponse<Void>> response =
                handler.handleWcsException(new WcsException("CITY_REGION_INVALID_CODE", "区域编号必须为 4 位，只能包含字母、数字或下划线"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).isEqualTo("区域编号必须为 4 位，只能包含字母、数字或下划线");
        assertThat(output.getOut()).contains("业务异常").contains("CITY_REGION_INVALID_CODE").contains("区域编号必须为 4 位");
    }

    @Test
    void handleValidationReturnsChineseMessage(CapturedOutput output) {
        MDC.put(TraceIds.MDC_KEY, "trace-002");

        ResponseEntity<ApiResponse<Void>> response =
                handler.handleValidation(new ConstraintViolationException("positionNameEn 不能包含中文字符", Collections.emptySet()));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).isEqualTo("请求参数校验失败");
        assertThat(output.getOut()).contains("参数校验异常");
    }

    @Test
    void handleAuthenticationReturnsChineseMessage(CapturedOutput output) {
        MDC.put(TraceIds.MDC_KEY, "trace-003");

        ResponseEntity<ApiResponse<Void>> response =
                handler.handleAuthentication(new BadCredentialsException("用户名或密码错误"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).isEqualTo("身份验证失败");
        assertThat(output.getOut()).contains("认证异常");
    }

    @Test
    void handleDatabaseAndUnexpectedReturnChinesePrefix(CapturedOutput output) {
        MDC.put(TraceIds.MDC_KEY, "trace-004");

        ResponseEntity<ApiResponse<Void>> databaseResponse =
                handler.handleDatabaseException(new DataAccessResourceFailureException("outer", new RuntimeException("数据库连接失败")));
        ResponseEntity<ApiResponse<Void>> unexpectedResponse =
                handler.handleUnexpected(new RuntimeException("空指针模拟"));

        assertThat(databaseResponse.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(databaseResponse.getBody()).isNotNull();
        assertThat(databaseResponse.getBody().message()).isEqualTo("数据库异常：数据库连接失败");
        assertThat(unexpectedResponse.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(unexpectedResponse.getBody()).isNotNull();
        assertThat(unexpectedResponse.getBody().message()).isEqualTo("系统内部异常：空指针模拟");
        assertThat(output.getOut()).contains("数据库异常").contains("未预期异常");
    }
}
