package com.worldline.wcs.web.system.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.web.system.base.service.LogonHisService;
import com.worldline.wcs.web.system.base.dto.LogonHisDto;
import com.worldline.wcs.web.system.base.dto.LogonHisFilterDto;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import com.worldline.wcs.base.jpa.system.entity.LogonHis;
import com.worldline.wcs.base.jpa.system.repository.LogonHisRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class LogonHisServiceTest {

    @Mock
    private LogonHisRepository logonHisRepository;

    @InjectMocks
    private LogonHisService logonHisService;

    @Test
    void queryPassesTrimmedFiltersAndMapsKnownLogoutType() {
        SearchCommonVO<LogonHisFilterDto> req = new SearchCommonVO<>();
        req.setPageIndex(2);
        req.setPageSize(5);
        LogonHisFilterDto filters = new LogonHisFilterDto();
        filters.setUserId(" admin ");
        filters.setClientIp(" 127.0.0.1 ");
        filters.setLoginTimeStart("2026-06-01 08:00:00");
        filters.setLoginTimeEnd("2026-06-01 18:00:00");
        req.setFilters(filters);

        LogonHis entity = new LogonHis();
        entity.setLogonEntityId(1);
        entity.setUserId("admin");
        entity.setClientIp("127.0.0.1");
        entity.setLoginTime(LocalDateTime.of(2026, 6, 1, 9, 0, 0));
        entity.setLogoutTime(LocalDateTime.of(2026, 6, 1, 9, 30, 0));
        entity.setLogoutType("10");

        when(logonHisRepository.query(
                eq("admin"),
                eq("127.0.0.1"),
                eq(LocalDateTime.of(2026, 6, 1, 8, 0, 0)),
                eq(LocalDateTime.of(2026, 6, 1, 18, 0, 0)),
                org.mockito.ArgumentMatchers.any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(entity)));

        PageInfo<LogonHisDto> page = logonHisService.query(req);

        assertThat(page.pageIndex()).isEqualTo(2);
        assertThat(page.pageSize()).isEqualTo(5);
        assertThat(page.total()).isEqualTo(1);
        assertThat(page.list()).hasSize(1);
        LogonHisDto dto = page.list().get(0);
        assertThat(dto.userId()).isEqualTo("admin");
        assertThat(dto.loginResult()).isEqualTo("正常退出");

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(logonHisRepository).query(
                eq("admin"),
                eq("127.0.0.1"),
                eq(LocalDateTime.of(2026, 6, 1, 8, 0, 0)),
                eq(LocalDateTime.of(2026, 6, 1, 18, 0, 0)),
                pageableCaptor.capture());
        assertThat(pageableCaptor.getValue().getPageNumber()).isEqualTo(1);
        assertThat(pageableCaptor.getValue().getPageSize()).isEqualTo(5);
        assertThat(pageableCaptor.getValue().getSort().getOrderFor("loginTime")).isNotNull();
        assertThat(pageableCaptor.getValue().getSort().getOrderFor("loginTime").getDirection().name()).isEqualTo("DESC");
    }

    @Test
    void queryLeavesUnknownLogoutTypeLabelsEmpty() {
        SearchCommonVO<LogonHisFilterDto> req = new SearchCommonVO<>();
        req.setPageIndex(1);
        req.setPageSize(10);

        LogonHis entity = new LogonHis();
        entity.setLogonEntityId(2);
        entity.setUserId("user2");
        entity.setLoginTime(LocalDateTime.of(2026, 6, 2, 9, 0, 0));
        entity.setLogoutType("UNKNOWN");

        when(logonHisRepository.query(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                org.mockito.ArgumentMatchers.any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(entity)));

        PageInfo<LogonHisDto> page = logonHisService.query(req);

        assertThat(page.list()).hasSize(1);
        assertThat(page.list().get(0).logoutType()).isEqualTo("UNKNOWN");
        assertThat(page.list().get(0).loginResult()).isNull();
    }
}
