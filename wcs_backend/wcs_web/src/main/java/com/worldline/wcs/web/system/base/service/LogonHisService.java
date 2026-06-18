package com.worldline.wcs.web.system.base.service;

import com.worldline.wcs.web.system.base.dto.LogonHisDto;
import com.worldline.wcs.web.system.base.dto.LogonHisFilterDto;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import com.worldline.wcs.base.jpa.system.entity.LogonHis;
import com.worldline.wcs.base.enums.LogonResultCode;
import com.worldline.wcs.base.jpa.system.repository.LogonHisRepository;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LogonHisService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Direction.DESC, "loginTime");

    private final LogonHisRepository logonHisRepository;

    public LogonHisService(LogonHisRepository logonHisRepository) {
        this.logonHisRepository = logonHisRepository;
    }

    @Transactional(readOnly = true)
    public PageInfo<LogonHisDto> query(SearchCommonVO<LogonHisFilterDto> req) {
        int pageIndex = Math.max(1, req == null ? 1 : req.getPageIndex());
        int pageSize = Math.max(0, req == null ? 10 : req.getPageSize());
        if (pageSize == 0) {
            pageSize = 1000;
        }

        LogonHisFilterDto filters = req == null ? null : req.getFilters();
        String userId = trimToNull(filters == null ? null : filters.getUserId());
        String clientIp = trimToNull(filters == null ? null : filters.getClientIp());
        LocalDateTime loginTimeStart = parseDateTime(filters == null ? null : filters.getLoginTimeStart());
        LocalDateTime loginTimeEnd = parseDateTime(filters == null ? null : filters.getLoginTimeEnd());

        Page<LogonHis> page = logonHisRepository.query(
                userId,
                clientIp,
                loginTimeStart,
                loginTimeEnd,
                PageRequest.of(pageIndex - 1, pageSize, DEFAULT_SORT));

        return PageInfo.of(pageIndex, pageSize, page.getTotalElements(), page.getContent().stream().map(this::toDto).toList());
    }

    private LogonHisDto toDto(LogonHis entity) {
        return new LogonHisDto(
                entity.getLogonEntityId(),
                entity.getUserId(),
                entity.getClientIp(),
                entity.getLoginTime(),
                entity.getLogoutTime(),
                entity.getLogoutType(),
                LogonResultCode.resolveLabel(entity.getLogoutType()));
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private LocalDateTime parseDateTime(String value) {
        String trimmed = trimToNull(value);
        if (trimmed == null) {
            return null;
        }
        try {
            return LocalDateTime.parse(trimmed, DATE_TIME_FORMATTER);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Invalid datetime: " + value, ex);
        }
    }
}
