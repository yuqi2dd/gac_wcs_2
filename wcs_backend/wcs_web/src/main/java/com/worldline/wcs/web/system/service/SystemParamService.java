package com.worldline.wcs.web.system.service;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.system.dto.PageInfo;
import com.worldline.wcs.web.system.dto.SearchCommonVO;
import com.worldline.wcs.web.system.dto.SystemParamCreateRequest;
import com.worldline.wcs.web.system.dto.SystemParamDetailDto;
import com.worldline.wcs.web.system.dto.SystemParamFilterDto;
import com.worldline.wcs.web.system.dto.SystemParamOptionDto;
import com.worldline.wcs.web.system.dto.SystemParamOptionsDto;
import com.worldline.wcs.web.system.dto.SystemParamUpdateRequest;
import com.worldline.wcs.web.system.entity.SystemParam;
import com.worldline.wcs.web.system.entity.SystemParamId;
import com.worldline.wcs.web.system.repository.SystemParamRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class SystemParamService {

    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final List<String> YES_NO_VALUES = Arrays.asList("Y", "N");

    private final SystemParamRepository systemParamRepository;
    private final JdbcTemplate jdbcTemplate;

    public SystemParamService(SystemParamRepository systemParamRepository, JdbcTemplate jdbcTemplate) {
        this.systemParamRepository = systemParamRepository;
        this.jdbcTemplate = jdbcTemplate;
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

        List<Object> whereArgs = new ArrayList<>();
        String where = buildWhere(paramName, paramValue, isvalid, whereArgs);
        Long total = jdbcTemplate.queryForObject("select count(1) from SM_SYSTEM_PARAM p " + where, Long.class, whereArgs.toArray());

        List<Object> queryArgs = new ArrayList<>(whereArgs);
        queryArgs.add((pageIndex - 1) * pageSize);
        queryArgs.add(pageSize);
        String dataSql = "select "
                + "p.ORG_ID, "
                + "p.TASK_TYPE_ID, "
                + "p.PARAM_NAME, "
                + "p.PARAM_VALUE, "
                + "p.PARAM_DESC, "
                + "p.PARAM_DESC_EN, "
                + "p.ISVALID, "
                + "p.UPDATE_DATE "
                + "from SM_SYSTEM_PARAM p "
                + where
                + " order by p.UPDATE_DATE desc nulls last, p.ORG_ID, p.TASK_TYPE_ID, p.PARAM_NAME "
                + "offset ? rows fetch next ? rows only";
        List<SystemParamDetailDto> list = jdbcTemplate.query(dataSql, (rs, rowNum) -> toDto(rs), queryArgs.toArray());

        return PageInfo.of(pageIndex, pageSize, total == null ? 0 : total, list);
    }

    @Transactional(readOnly = true)
    public SystemParamDetailDto getDetail(String orgId, String taskTypeId, String paramName) {
        return systemParamRepository.findById(buildId(orgId, taskTypeId, paramName))
                .map(this::toDto)
                .orElseThrow(() -> new WcsException("SYSTEM_PARAM_NOT_FOUND", "System param not found: " + orgId + "/" + taskTypeId + "/" + paramName));
    }

    @Transactional
    public void create(SystemParamCreateRequest req) {
        if (req == null) {
            throw new WcsException("SYSTEM_PARAM_INVALID_REQUEST", "request body is required");
        }
        SystemParamId id = buildId(req.getOrgId(), req.getTaskTypeId(), req.getParamName());
        if (systemParamRepository.existsById(id)) {
            throw new WcsException("SYSTEM_PARAM_EXISTS", "System param already exists: " + id.getOrgId() + "/" + id.getTaskTypeId() + "/" + id.getParamName());
        }

        SystemParam systemParam = new SystemParam();
        systemParam.setId(id);
        systemParam.setParamValue(requireText(req.getParamValue(), "paramValue is required"));
        systemParam.setParamDesc(trimToNull(req.getParamDesc()));
        systemParam.setParamDescEn(trimToNull(req.getParamDescEn()));
        systemParam.setIsvalid(validateYesNo(req.getIsvalid()));
        systemParam.setUpdateDate(new Date());
        systemParamRepository.save(systemParam);
    }

    @Transactional
    public void update(String orgId, String taskTypeId, String paramName, SystemParamUpdateRequest req) {
        if (req == null) {
            throw new WcsException("SYSTEM_PARAM_INVALID_REQUEST", "request body is required");
        }
        SystemParam systemParam = systemParamRepository.findById(buildId(orgId, taskTypeId, paramName))
                .orElseThrow(() -> new WcsException("SYSTEM_PARAM_NOT_FOUND", "System param not found: " + orgId + "/" + taskTypeId + "/" + paramName));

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
            throw new WcsException("SYSTEM_PARAM_NOT_FOUND", "System param not found: " + orgId + "/" + taskTypeId + "/" + paramName);
        }
        systemParamRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public SystemParamOptionsDto options() {
        return new SystemParamOptionsDto(
                distinctOptions("ORG_ID"),
                distinctOptions("TASK_TYPE_ID"),
                Arrays.asList(new SystemParamOptionDto("Y", "Y"), new SystemParamOptionDto("N", "N")));
    }

    private String buildWhere(String paramName, String paramValue, String isvalid, List<Object> args) {
        List<String> clauses = new ArrayList<>();
        if (StringUtils.hasText(paramName)) {
            clauses.add("upper(p.PARAM_NAME) like upper(?)");
            args.add("%" + paramName + "%");
        }
        if (StringUtils.hasText(paramValue)) {
            clauses.add("upper(p.PARAM_VALUE) like upper(?)");
            args.add("%" + paramValue + "%");
        }
        if (StringUtils.hasText(isvalid)) {
            clauses.add("p.ISVALID = ?");
            args.add(isvalid.toUpperCase());
        }
        return clauses.isEmpty() ? "" : " where " + String.join(" and ", clauses);
    }

    private List<SystemParamOptionDto> distinctOptions(String column) {
        String sql = "select distinct trim(" + column + ") as OPTION_VALUE "
                + "from SM_SYSTEM_PARAM "
                + "where " + column + " is not null and trim(" + column + ") is not null "
                + "order by trim(" + column + ")";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            String value = trimToNull(rs.getString("OPTION_VALUE"));
            return new SystemParamOptionDto(value, value);
        });
    }

    private SystemParamDetailDto toDto(ResultSet rs) throws SQLException {
        String paramDesc = trimToNull(rs.getString("PARAM_DESC"));
        String paramDescEn = trimToNull(rs.getString("PARAM_DESC_EN"));
        Timestamp updateDate = rs.getTimestamp("UPDATE_DATE");
        return new SystemParamDetailDto(
                trimToNull(rs.getString("ORG_ID")),
                trimToNull(rs.getString("TASK_TYPE_ID")),
                trimToNull(rs.getString("PARAM_NAME")),
                trimToNull(rs.getString("PARAM_VALUE")),
                paramDesc,
                paramDescEn,
                firstNonBlank(paramDesc, paramDescEn),
                trimToNull(rs.getString("ISVALID")),
                updateDate == null ? null : DATE_TIME_FORMAT.format(updateDate.toLocalDateTime()));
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

    private SystemParamId buildId(String orgId, String taskTypeId, String paramName) {
        SystemParamId id = new SystemParamId();
        id.setOrgId(requireText(orgId, "orgId is required"));
        id.setTaskTypeId(requireText(taskTypeId, "taskTypeId is required"));
        id.setParamName(requireText(paramName, "paramName is required"));
        return id;
    }

    private String validateYesNo(String value) {
        String normalized = requireText(value, "isvalid is required").toUpperCase();
        if (!YES_NO_VALUES.contains(normalized)) {
            throw new WcsException("SYSTEM_PARAM_INVALID_VALUE", "isvalid is invalid: " + value);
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
        return DATE_TIME_FORMAT.format(new Timestamp(value.getTime()).toLocalDateTime());
    }
}
