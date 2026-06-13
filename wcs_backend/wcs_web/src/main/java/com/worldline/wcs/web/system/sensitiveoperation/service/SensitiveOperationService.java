package com.worldline.wcs.web.system.sensitiveoperation.service;

import com.worldline.wcs.web.system.dto.PageInfo;
import com.worldline.wcs.web.system.dto.SearchCommonVO;
import com.worldline.wcs.web.system.sensitiveoperation.dto.SensitiveOperationDto;
import com.worldline.wcs.web.system.sensitiveoperation.dto.SensitiveOperationFilterDto;
import com.worldline.wcs.web.system.sensitiveoperation.entity.AppSensitiveHis;
import com.worldline.wcs.web.system.sensitiveoperation.repository.AppSensitiveHisRepository;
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
public class SensitiveOperationService {

    static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AppSensitiveHisRepository appSensitiveHisRepository;

    public SensitiveOperationService(AppSensitiveHisRepository appSensitiveHisRepository) {
        this.appSensitiveHisRepository = appSensitiveHisRepository;
    }

    @Transactional(readOnly = true)
    public PageInfo<SensitiveOperationDto> query(SearchCommonVO<SensitiveOperationFilterDto> req) {
        int pageIndex = Math.max(1, req == null ? 1 : req.getPageIndex());
        int pageSize = Math.max(0, req == null ? 10 : req.getPageSize());
        if (pageSize == 0) {
            pageSize = 1000;
        }

        SensitiveOperationFilterDto filters = req == null ? null : req.getFilters();
        String modelType = filters == null ? null : trimToNull(filters.getModelType());
        String operateType = filters == null ? null : trimToNull(filters.getOperateType());
        String operator = filters == null ? null : trimToNull(filters.getOperator());
        Date operateTimeFrom = parseDateTime(filters == null ? null : filters.getOperateTimeFrom());
        Date operateTimeTo = parseDateTime(filters == null ? null : filters.getOperateTimeTo());

        Page<AppSensitiveHis> page = appSensitiveHisRepository.findAll(
                buildSpec(modelType, operateType, operator, operateTimeFrom, operateTimeTo),
                PageRequest.of(pageIndex - 1, pageSize, Sort.by(Sort.Order.desc("operateTime"), Sort.Order.desc("id"))));

        return PageInfo.of(pageIndex, pageSize, page.getTotalElements(), page.getContent().stream().map(this::toDto).toList());
    }

    Specification<AppSensitiveHis> buildSpec(
            String modelType,
            String operateType,
            String operator,
            Date operateTimeFrom,
            Date operateTimeTo) {
        return (root, query, cb) -> {
            var predicate = cb.conjunction();
            if (StringUtils.hasText(modelType)) {
                predicate = cb.and(predicate, cb.equal(root.get("modelType"), modelType));
            }
            if (StringUtils.hasText(operateType)) {
                predicate = cb.and(predicate, cb.equal(root.get("operateType"), operateType));
            }
            if (StringUtils.hasText(operator)) {
                predicate = cb.and(predicate, cb.equal(root.get("operator"), operator));
            }
            if (operateTimeFrom != null) {
                predicate = cb.and(predicate, cb.greaterThanOrEqualTo(root.get("operateTime"), operateTimeFrom));
            }
            if (operateTimeTo != null) {
                predicate = cb.and(predicate, cb.lessThanOrEqualTo(root.get("operateTime"), operateTimeTo));
            }
            return predicate;
        };
    }

    private SensitiveOperationDto toDto(AppSensitiveHis entity) {
        return new SensitiveOperationDto(
                entity.getId(),
                trimToNull(entity.getModelType()),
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

    private Date parseDateTime(String value) {
        String normalized = trimToNull(value);
        if (!StringUtils.hasText(normalized)) {
            return null;
        }
        LocalDateTime dateTime = LocalDateTime.parse(normalized, DATE_TIME_FORMAT);
        return Date.from(dateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
