package com.worldline.wcs.web.system.base.service;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import com.worldline.wcs.web.system.base.dto.SystemParamCreateRequest;
import com.worldline.wcs.web.system.base.dto.SystemParamDetailDto;
import com.worldline.wcs.web.system.base.dto.SystemParamFilterDto;
import com.worldline.wcs.web.system.base.dto.SystemParamOptionDto;
import com.worldline.wcs.web.system.base.dto.SystemParamOptionsDto;
import com.worldline.wcs.web.system.base.dto.SystemParamUpdateRequest;
import com.worldline.wcs.base.jpa.system.entity.SystemParam;
import com.worldline.wcs.base.jpa.system.entity.SystemParamId;
import com.worldline.wcs.base.jpa.system.repository.SystemParamRepository;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class SystemParamService {

    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final List<String> YES_NO_VALUES = Arrays.asList("Y", "N");

    private final SystemParamRepository systemParamRepository;

    public SystemParamService(SystemParamRepository systemParamRepository) {
        this.systemParamRepository = systemParamRepository;
    }

    @Transactional(readOnly = true)
    public PageInfo<SystemParamDetailDto> query(SearchCommonVO<SystemParamFilterDto> req) {
        int pageIndex = Math.max(1, req == null ? 1 : req.getPageIndex());
        int pageSize = Math.max(0, req == null ? 10 : req.getPageSize());
        if (pageSize == 0) {
            pageSize = 1000;
        }

        SystemParamFilterDto filters = req == null ? null : req.getFilters();
        String paramName = filters == null ? null : trimToNull(filters.getParamName());
        String paramValue = filters == null ? null : trimToNull(filters.getParamValue());
        String isvalid = filters == null ? null : trimToNull(filters.getIsvalid());

        Page<SystemParam> page = systemParamRepository.findAll(
                buildSpec(paramName, paramValue, isvalid),
                PageRequest.of(pageIndex - 1, pageSize));

        return PageInfo.of(pageIndex, pageSize, page.getTotalElements(), page.getContent().stream().map(this::toDto).toList());
    }

    @Transactional(readOnly = true)
    public SystemParamDetailDto getDetail(String orgId, String taskTypeId, String paramName) {
        return systemParamRepository.findById(buildId(orgId, taskTypeId, paramName))
                .map(this::toDto)
                .orElseThrow(() -> new WcsException("SYSTEM_PARAM_NOT_FOUND", "系统参数不存在：" + orgId + "/" + taskTypeId + "/" + paramName));
    }

    @Transactional
    public void create(SystemParamCreateRequest req) {
        if (req == null) {
            throw new WcsException("SYSTEM_PARAM_INVALID_REQUEST", "请求体不能为空");
        }
        SystemParamId id = buildId(req.getOrgId(), req.getTaskTypeId(), req.getParamName());
        if (systemParamRepository.existsById(id)) {
            throw new WcsException("SYSTEM_PARAM_EXISTS", "系统参数已存在：" + id.getOrgId() + "/" + id.getTaskTypeId() + "/" + id.getParamName());
        }

        SystemParam systemParam = new SystemParam();
        systemParam.setId(id);
        systemParam.setParamValue(requireText(req.getParamValue(), "paramValue 不能为空"));
        systemParam.setParamDesc(trimToNull(req.getParamDesc()));
        systemParam.setParamDescEn(trimToNull(req.getParamDescEn()));
        systemParam.setIsvalid(validateYesNo(req.getIsvalid()));
        systemParam.setUpdateDate(new Date());
        systemParamRepository.save(systemParam);
    }

    @Transactional
    public void update(String orgId, String taskTypeId, String paramName, SystemParamUpdateRequest req) {
        if (req == null) {
            throw new WcsException("SYSTEM_PARAM_INVALID_REQUEST", "请求体不能为空");
        }
        SystemParam systemParam = systemParamRepository.findById(buildId(orgId, taskTypeId, paramName))
                .orElseThrow(() -> new WcsException("SYSTEM_PARAM_NOT_FOUND", "系统参数不存在：" + orgId + "/" + taskTypeId + "/" + paramName));

        if (req.getParamValue() != null) {
            systemParam.setParamValue(req.getParamValue().trim());
        }
        if (req.getParamDesc() != null) {
            systemParam.setParamDesc(trimToNull(req.getParamDesc()));
        }
        if (req.getParamDescEn() != null) {
            systemParam.setParamDescEn(trimToNull(req.getParamDescEn()));
        }
        if (req.getIsvalid() != null) {
            systemParam.setIsvalid(validateYesNo(req.getIsvalid()));
        }
        systemParam.setUpdateDate(new Date());
        systemParamRepository.save(systemParam);
    }

    @Transactional
    public void delete(String orgId, String taskTypeId, String paramName) {
        SystemParamId id = buildId(orgId, taskTypeId, paramName);
        if (!systemParamRepository.existsById(id)) {
            throw new WcsException("SYSTEM_PARAM_NOT_FOUND", "系统参数不存在：" + orgId + "/" + taskTypeId + "/" + paramName);
        }
        systemParamRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public SystemParamOptionsDto options() {
        return new SystemParamOptionsDto(
                toOptions(systemParamRepository.findDistinctOrgIds()),
                toOptions(systemParamRepository.findDistinctTaskTypeIds()),
                Arrays.asList(new SystemParamOptionDto("Y", "Y"), new SystemParamOptionDto("N", "N")));
    }

    private SystemParamDetailDto toDto(SystemParam systemParam) {
        String paramDesc = trimToNull(systemParam.getParamDesc());
        String paramDescEn = trimToNull(systemParam.getParamDescEn());
        return new SystemParamDetailDto(
                trimToNull(systemParam.getId().getOrgId()),
                trimToNull(systemParam.getId().getTaskTypeId()),
                trimToNull(systemParam.getId().getParamName()),
                trimToNull(systemParam.getParamValue()),
                paramDesc,
                paramDescEn,
                firstNonBlank(paramDesc, paramDescEn),
                trimToNull(systemParam.getIsvalid()),
                formatDate(systemParam.getUpdateDate()));
    }

    private Specification<SystemParam> buildSpec(String paramName, String paramValue, String isvalid) {
        return (root, query, cb) -> {
            if (!isCountQuery(query)) {
                query.orderBy(
                        cb.desc(root.get("updateDate")),
                        cb.asc(root.get("id").get("orgId")),
                        cb.asc(root.get("id").get("taskTypeId")),
                        cb.asc(root.get("id").get("paramName")));
            }
            var predicate = cb.conjunction();
            if (StringUtils.hasText(paramName)) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("id").get("paramName")), "%" + paramName.toLowerCase() + "%"));
            }
            if (StringUtils.hasText(paramValue)) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("paramValue")), "%" + paramValue.toLowerCase() + "%"));
            }
            if (StringUtils.hasText(isvalid)) {
                predicate = cb.and(predicate, cb.equal(root.get("isvalid"), isvalid.toUpperCase()));
            }
            return predicate;
        };
    }

    private static boolean isCountQuery(jakarta.persistence.criteria.CriteriaQuery<?> query) {
        return Long.class.equals(query.getResultType()) || long.class.equals(query.getResultType());
    }

    private List<SystemParamOptionDto> toOptions(List<String> values) {
        return values.stream()
                .map(this::trimToNull)
                .filter(StringUtils::hasText)
                .map(value -> new SystemParamOptionDto(value, value))
                .toList();
    }

    private SystemParamId buildId(String orgId, String taskTypeId, String paramName) {
        SystemParamId id = new SystemParamId();
        id.setOrgId(requireText(orgId, "orgId 不能为空"));
        id.setTaskTypeId(requireText(taskTypeId, "taskTypeId 不能为空"));
        id.setParamName(requireText(paramName, "paramName 不能为空"));
        return id;
    }

    private String validateYesNo(String value) {
        String normalized = requireText(value, "isvalid 不能为空").toUpperCase();
        if (!YES_NO_VALUES.contains(normalized)) {
            throw new WcsException("SYSTEM_PARAM_INVALID_VALUE", "isvalid 的值不合法：" + value);
        }
        return normalized;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("SYSTEM_PARAM_INVALID_REQUEST", message);
        }
        return value.trim();
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value;
            }
        }
        return null;
    }

    private String formatDate(Date value) {
        if (value == null) {
            return null;
        }
        return DATE_TIME_FORMAT.format(value.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime());
    }
}
