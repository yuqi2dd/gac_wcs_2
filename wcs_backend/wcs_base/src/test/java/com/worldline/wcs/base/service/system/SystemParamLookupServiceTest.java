package com.worldline.wcs.base.service.system;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.config.SystemParamCacheProperties;
import com.worldline.wcs.base.jpa.system.SystemParam;
import com.worldline.wcs.base.jpa.system.SystemParamId;
import com.worldline.wcs.base.jpa.system.SystemParamRepository;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class SystemParamLookupServiceTest {

    private static final Pageable FIRST_RESULT = PageRequest.of(0, 1);

    @Mock
    private SystemParamRepository systemParamRepository;

    private SystemParamLookupService service;

    @BeforeEach
    void setUp() {
        service = newService(defaultProperties());
    }

    @Test
    void getParamValueUsesAllScopeWhenOrgAndTaskTypeOmitted() {
        SystemParam param = param("CBIS_ROLE", "ROLE001,ROLE002");
        when(systemParamRepository.findValidByNameWithFallback(
                eq("CBIS_ROLE"),
                eq(SystemParamConstants.ORG_ALL),
                eq(SystemParamConstants.TASK_TYPE_ALL),
                eq(FIRST_RESULT)))
                .thenReturn(List.of(param));

        assertThat(service.getParamValue("CBIS_ROLE")).isEqualTo("ROLE001,ROLE002");
    }

    @Test
    void getParamValueCachesResolvedValue() {
        SystemParam param = param("CBIS_ROLE", "ROLE001");
        when(systemParamRepository.findValidByNameWithFallback(
                eq("CBIS_ROLE"),
                eq(SystemParamConstants.ORG_ALL),
                eq(SystemParamConstants.TASK_TYPE_ALL),
                eq(FIRST_RESULT)))
                .thenReturn(List.of(param));

        assertThat(service.getParamValue("CBIS_ROLE")).isEqualTo("ROLE001");
        assertThat(service.getParamValue("CBIS_ROLE")).isEqualTo("ROLE001");

        verify(systemParamRepository, times(1)).findValidByNameWithFallback(
                eq("CBIS_ROLE"),
                eq(SystemParamConstants.ORG_ALL),
                eq(SystemParamConstants.TASK_TYPE_ALL),
                eq(FIRST_RESULT));
    }

    @Test
    void getParamValueReloadsAfterTtlExpires() throws InterruptedException {
        SystemParamCacheProperties properties = defaultProperties();
        properties.setTtl(Duration.ofMillis(50));
        service = newService(properties);

        SystemParam first = param("CBIS_ROLE", "ROLE001");
        SystemParam second = param("CBIS_ROLE", "ROLE002");
        when(systemParamRepository.findValidByNameWithFallback(
                eq("CBIS_ROLE"),
                eq(SystemParamConstants.ORG_ALL),
                eq(SystemParamConstants.TASK_TYPE_ALL),
                eq(FIRST_RESULT)))
                .thenReturn(List.of(first))
                .thenReturn(List.of(second));

        assertThat(service.getParamValue("CBIS_ROLE")).isEqualTo("ROLE001");
        Thread.sleep(80);
        assertThat(service.getParamValue("CBIS_ROLE")).isEqualTo("ROLE002");

        verify(systemParamRepository, times(2)).findValidByNameWithFallback(
                eq("CBIS_ROLE"),
                eq(SystemParamConstants.ORG_ALL),
                eq(SystemParamConstants.TASK_TYPE_ALL),
                eq(FIRST_RESULT));
    }

    @Test
    void getParamValueSkipsCacheWhenDisabled() {
        SystemParamCacheProperties properties = defaultProperties();
        properties.setEnabled(false);
        service = newService(properties);

        SystemParam param = param("CBIS_ROLE", "ROLE001");
        when(systemParamRepository.findValidByNameWithFallback(
                eq("CBIS_ROLE"),
                eq(SystemParamConstants.ORG_ALL),
                eq(SystemParamConstants.TASK_TYPE_ALL),
                eq(FIRST_RESULT)))
                .thenReturn(List.of(param));

        assertThat(service.getParamValue("CBIS_ROLE")).isEqualTo("ROLE001");
        assertThat(service.getParamValue("CBIS_ROLE")).isEqualTo("ROLE001");

        verify(systemParamRepository, times(2)).findValidByNameWithFallback(
                eq("CBIS_ROLE"),
                eq(SystemParamConstants.ORG_ALL),
                eq(SystemParamConstants.TASK_TYPE_ALL),
                eq(FIRST_RESULT));
    }

    @Test
    void getParamValueDbAlwaysReadsDatabase() {
        SystemParam param = param("CBIS_ROLE", "ROLE001");
        when(systemParamRepository.findValidByNameWithFallback(
                eq("CBIS_ROLE"),
                eq(SystemParamConstants.ORG_ALL),
                eq(SystemParamConstants.TASK_TYPE_ALL),
                eq(FIRST_RESULT)))
                .thenReturn(List.of(param));

        assertThat(service.getParamValueDb("CBIS_ROLE")).isEqualTo("ROLE001");
        assertThat(service.getParamValueDb("CBIS_ROLE")).isEqualTo("ROLE001");

        verify(systemParamRepository, times(2)).findValidByNameWithFallback(
                eq("CBIS_ROLE"),
                eq(SystemParamConstants.ORG_ALL),
                eq(SystemParamConstants.TASK_TYPE_ALL),
                eq(FIRST_RESULT));
    }

    @Test
    void getParamValueBypassesCacheForVildcodeFlag() {
        SystemParam param = param(SystemParamConstants.VILDCODE_FLAG, "Y");
        when(systemParamRepository.findValidByNameWithFallback(
                eq(SystemParamConstants.VILDCODE_FLAG),
                eq(SystemParamConstants.ORG_ALL),
                eq(SystemParamConstants.TASK_TYPE_ALL),
                eq(FIRST_RESULT)))
                .thenReturn(List.of(param));

        assertThat(service.getParamValue(SystemParamConstants.VILDCODE_FLAG)).isEqualTo("Y");
        assertThat(service.getParamValue(SystemParamConstants.VILDCODE_FLAG)).isEqualTo("Y");

        verify(systemParamRepository, times(2)).findValidByNameWithFallback(
                eq(SystemParamConstants.VILDCODE_FLAG),
                eq(SystemParamConstants.ORG_ALL),
                eq(SystemParamConstants.TASK_TYPE_ALL),
                eq(FIRST_RESULT));
    }

    @Test
    void getParamValueNormalizesBlankScopeToAll() {
        when(systemParamRepository.findValidByNameWithFallback(
                eq("EXPORT_LIMIT"),
                eq(SystemParamConstants.ORG_ALL),
                eq(SystemParamConstants.TASK_TYPE_ALL),
                eq(FIRST_RESULT)))
                .thenReturn(List.of());

        assertThat(service.getParamValue("EXPORT_LIMIT", " ", " ")).isNull();

        ArgumentCaptor<String> orgCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> taskTypeCaptor = ArgumentCaptor.forClass(String.class);
        verify(systemParamRepository).findValidByNameWithFallback(
                eq("EXPORT_LIMIT"),
                orgCaptor.capture(),
                taskTypeCaptor.capture(),
                eq(FIRST_RESULT));
        assertThat(orgCaptor.getValue()).isEqualTo(SystemParamConstants.ORG_ALL);
        assertThat(taskTypeCaptor.getValue()).isEqualTo(SystemParamConstants.ORG_ALL);
    }

    @Test
    void getParamValueWithDefaultReturnsFallbackWhenMissing() {
        when(systemParamRepository.findValidByNameWithFallback(
                eq("OB_TRY_TIMES"),
                eq(SystemParamConstants.ORG_ALL),
                eq(SystemParamConstants.TASK_TYPE_ALL),
                eq(FIRST_RESULT)))
                .thenReturn(List.of());

        assertThat(service.getParamValueWithDefault("OB_TRY_TIMES", "3")).isEqualTo("3");
    }

    @Test
    void getParamValueDbWithDefaultReturnsFallbackWhenMissing() {
        when(systemParamRepository.findValidByNameWithFallback(
                eq("OB_TRY_TIMES"),
                eq(SystemParamConstants.ORG_ALL),
                eq(SystemParamConstants.TASK_TYPE_ALL),
                eq(FIRST_RESULT)))
                .thenReturn(List.of());

        assertThat(service.getParamValueDbWithDefault("OB_TRY_TIMES", "3")).isEqualTo("3");
    }

    @Test
    void findParamReturnsEmptyWhenParamNameBlank() {
        assertThat(service.findParam(" ", null, null)).isEmpty();
    }

    private SystemParamLookupService newService(SystemParamCacheProperties properties) {
        return new SystemParamLookupService(systemParamRepository, properties);
    }

    private SystemParamCacheProperties defaultProperties() {
        SystemParamCacheProperties properties = new SystemParamCacheProperties();
        properties.setEnabled(true);
        properties.setTtl(Duration.ofMinutes(3));
        properties.setMaximumSize(10_000);
        return properties;
    }

    private SystemParam param(String paramName, String paramValue) {
        SystemParamId id = new SystemParamId();
        id.setOrgId(SystemParamConstants.ORG_ALL);
        id.setTaskTypeId(SystemParamConstants.TASK_TYPE_ALL);
        id.setParamName(paramName);
        SystemParam param = new SystemParam();
        param.setId(id);
        param.setParamValue(paramValue);
        param.setIsvalid(SystemParamConstants.ISVALID_YES);
        return param;
    }
}
