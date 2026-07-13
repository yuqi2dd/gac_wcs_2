package com.worldline.wcs.web.desensitization.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.system.User;
import com.worldline.wcs.base.jpa.system.UserRepository;
import com.worldline.wcs.base.service.system.SystemParamLookupService;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.desensitization.auth.dto.DesensitizationAuthDtos.ApprovalStatusResponse;
import com.worldline.wcs.web.desensitization.auth.dto.DesensitizationAuthDtos.BatchApplyRequest;
import com.worldline.wcs.web.desensitization.auth.dto.DesensitizationAuthDtos.BatchApplyResponse;
import com.worldline.wcs.web.desensitization.auth.dto.DesensitizationAuthDtos.StartViewingRequest;
import com.worldline.wcs.web.desensitization.auth.dto.DesensitizationAuthDtos.StartViewingResponse;
import com.worldline.wcs.web.desensitization.auth.service.DesensitizationAuthService;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

@ExtendWith(MockitoExtension.class)
class DesensitizationAuthServiceTest {

    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;

    @Mock
    private SystemParamLookupService systemParamLookupService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CurrentRequestContextService currentRequestContextService;

    @InjectMocks
    private DesensitizationAuthService desensitizationAuthService;

    @Test
    void checkEnabledUsesDefaultOpenValue() {
        when(systemParamLookupService.getParamValueDbWithDefault("DESEN_ENABLED", "Y")).thenReturn("Y");

        var response = desensitizationAuthService.checkEnabled();

        assertThat(response.open()).isTrue();
        assertThat(response.result()).isEqualTo("Y");
    }

    @Test
    void approvalStatusReturnsViewingRemainingSeconds() {
        LocalDateTime now = LocalDateTime.now();
        when(currentRequestContextService.currentUserId()).thenReturn("u1");
        when(jdbcTemplate.queryForList(contains("SM_DESENSITIZATION_APPROVAL"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.of(
                        "APPROVALSTATUS", "APPROVED",
                        "VALIDSTARTTIME", Timestamp.valueOf(now.minusMinutes(1)),
                        "VALIDENDTIME", Timestamp.valueOf(now.plusMinutes(3)),
                        "ID", "A1")));

        ApprovalStatusResponse response = desensitizationAuthService.checkApprovalStatus(null, "CN001");

        assertThat(response.status()).isEqualTo("APPROVED_VIEWING");
        assertThat(response.result()).startsWith("APPROVED_VIEWING:");
        assertThat(response.remainingSeconds()).isPositive();
    }

    @Test
    void batchApplyAutoApprovesWhiteListUser() {
        User user = new User();
        user.setUserId("u1");
        user.setUserNameCn("张三");
        when(currentRequestContextService.currentUserId()).thenReturn("u1");
        when(jdbcTemplate.queryForList(contains("SM_DESENSITIZATION_APPROVAL"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of());
        when(userRepository.findFirstByUserId("u1")).thenReturn(Optional.of(user));
        when(jdbcTemplate.queryForObject(contains("from CM_CASE_SUM"), any(MapSqlParameterSource.class), eq(String.class)))
                .thenReturn("客户A");
        when(systemParamLookupService.getParamValue("DESEN_WHITELIST")).thenReturn("u1,u2");
        when(jdbcTemplate.update(contains("insert into SM_DESENSITIZATION_APPROVAL"), any(MapSqlParameterSource.class)))
                .thenReturn(1);

        BatchApplyResponse response = desensitizationAuthService.batchApply(new BatchApplyRequest(List.of("CN001", "CN001")));

        ArgumentCaptor<MapSqlParameterSource> captor = ArgumentCaptor.forClass(MapSqlParameterSource.class);
        verify(jdbcTemplate).update(contains("insert into SM_DESENSITIZATION_APPROVAL"), captor.capture());
        assertThat(response.successCount()).isEqualTo(1);
        assertThat(response.failCount()).isZero();
        assertThat(captor.getValue().getValue("approvalStatus")).isEqualTo("APPROVED");
    }

    @Test
    void startViewingWritesValidWindow() {
        when(currentRequestContextService.currentUserId()).thenReturn("u1");
        when(jdbcTemplate.queryForList(contains("APPROVAL_STATUS = 'APPROVED'"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.of("ID", "A1")));
        when(systemParamLookupService.getParamValue("DESEN_VIEW_DURATION")).thenReturn("10");
        when(jdbcTemplate.update(contains("VALID_START_TIME"), any(MapSqlParameterSource.class))).thenReturn(1);

        StartViewingResponse response = desensitizationAuthService.startViewing(
                new StartViewingRequest(null, "CN001"));

        assertThat(response.success()).isTrue();
        assertThat(response.result()).isEqualTo("SUCCESS");
        verify(jdbcTemplate).update(contains("VALID_START_TIME"), any(MapSqlParameterSource.class));
    }

    @Test
    void startViewingReopensExpiredWindow() {
        LocalDateTime expiredStart = LocalDateTime.now().minusMinutes(20);
        LocalDateTime expiredEnd = LocalDateTime.now().minusMinutes(10);
        when(currentRequestContextService.currentUserId()).thenReturn("u1");
        when(jdbcTemplate.queryForList(contains("APPROVAL_STATUS = 'APPROVED'"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.of(
                        "ID", "A1",
                        "VALIDSTARTTIME", Timestamp.valueOf(expiredStart),
                        "VALIDENDTIME", Timestamp.valueOf(expiredEnd))));
        when(systemParamLookupService.getParamValue("DESEN_VIEW_DURATION")).thenReturn("10");
        when(jdbcTemplate.update(contains("VALID_END_TIME < :currentTime"), any(MapSqlParameterSource.class)))
                .thenReturn(1);

        StartViewingResponse response = desensitizationAuthService.startViewing(
                new StartViewingRequest(null, "CN001"));

        assertThat(response.success()).isTrue();
        assertThat(response.result()).isEqualTo("SUCCESS");
        verify(jdbcTemplate).update(contains("VALID_END_TIME < :currentTime"), any(MapSqlParameterSource.class));
    }
}
