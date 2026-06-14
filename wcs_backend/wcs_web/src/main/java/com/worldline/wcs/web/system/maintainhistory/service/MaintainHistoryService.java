package com.worldline.wcs.web.system.maintainhistory.service;

import com.worldline.wcs.web.system.dto.PageInfo;
import com.worldline.wcs.web.system.dto.SearchCommonVO;
import com.worldline.wcs.web.system.maintainhistory.dto.MaintainHistoryDto;
import com.worldline.wcs.web.system.maintainhistory.dto.MaintainHistoryFilterDto;
import com.worldline.wcs.web.system.maintainhistory.entity.MaintainHistory;
import com.worldline.wcs.web.system.maintainhistory.repository.MaintainHistoryRepository;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class MaintainHistoryService {

    static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final MaintainHistoryRepository maintainHistoryRepository;

    public MaintainHistoryService(MaintainHistoryRepository maintainHistoryRepository) {
        this.maintainHistoryRepository = maintainHistoryRepository;
    }

    @Transactional(readOnly = true)
    public PageInfo<MaintainHistoryDto> query(SearchCommonVO<MaintainHistoryFilterDto> req) {
        int pageIndex = Math.max(1, req == null ? 1 : req.getPageIndex());
        int pageSize = Math.max(0, req == null ? 10 : req.getPageSize());
        if (pageSize == 0) {
            pageSize = 1000;
        }

        MaintainHistoryFilterDto filters = req == null ? null : req.getFilters();
        String modleType = trimToNull(filters == null ? null : filters.getModleType());
        String operateType = trimToNull(filters == null ? null : filters.getOperateType());
        String operator = trimToNull(filters == null ? null : filters.getOperator());

        Page<MaintainHistory> page = maintainHistoryRepository.findAll(
                buildSpec(modleType, operateType, operator),
                PageRequest.of(pageIndex - 1, pageSize, Sort.by(Sort.Order.desc("operateTime"), Sort.Order.desc("logId"))));

        return PageInfo.of(pageIndex, pageSize, page.getTotalElements(), page.getContent().stream().map(this::toDto).toList());
    }

    Specification<MaintainHistory> buildSpec(String modleType, String operateType, String operator) {
        return (root, query, cb) -> {
            var predicate = cb.conjunction();
            if (StringUtils.hasText(modleType)) {
                predicate = cb.and(predicate, cb.like(root.get("modleType"), "%" + modleType + "%"));
            }
            if (StringUtils.hasText(operateType)) {
                predicate = cb.and(predicate, cb.like(root.get("operateType"), "%" + operateType + "%"));
            }
            if (StringUtils.hasText(operator)) {
                predicate = cb.and(predicate, cb.like(root.get("operator"), "%" + operator + "%"));
            }
            return predicate;
        };
    }

    private MaintainHistoryDto toDto(MaintainHistory entity) {
        return new MaintainHistoryDto(
                trimToNull(entity.getLogId()),
                trimToNull(entity.getModleType()),
                trimToNull(entity.getOperateType()),
                trimToNull(entity.getOperator()),
                formatDateTime(entity.getOperateTime()),
                trimToNull(entity.getContent()));
    }

    private String formatDateTime(Date value) {
        if (value == null) {
            return null;
        }
        return DATE_TIME_FORMAT.format(value.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
