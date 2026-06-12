package com.worldline.wcs.web.system.service;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.system.dto.ModelTypeCreateRequest;
import com.worldline.wcs.web.system.dto.ModelTypeDto;
import com.worldline.wcs.web.system.dto.ModelTypeFilterDto;
import com.worldline.wcs.web.system.dto.ModelTypeUpdateRequest;
import com.worldline.wcs.web.system.dto.PageInfo;
import com.worldline.wcs.web.system.dto.SearchCommonVO;
import com.worldline.wcs.web.system.entity.ModelType;
import com.worldline.wcs.web.system.repository.ModelTypeRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ModelTypeService {

    private static final List<String> YES_NO_VALUES = Arrays.asList("Y", "N");

    private final ModelTypeRepository modelTypeRepository;
    private final JdbcTemplate jdbcTemplate;

    public ModelTypeService(ModelTypeRepository modelTypeRepository, JdbcTemplate jdbcTemplate) {
        this.modelTypeRepository = modelTypeRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public PageInfo<ModelTypeDto> query(SearchCommonVO<ModelTypeFilterDto> req) {
        int pageIndex = Math.max(1, req == null ? 1 : req.getPageIndex());
        int pageSize = Math.max(0, req == null ? 10 : req.getPageSize());
        if (pageSize == 0) {
            pageSize = 1000;
        }

        ModelTypeFilterDto filters = req == null ? null : req.getFilters();
        String modelTypeId = filters == null ? null : trimToNull(filters.getModelTypeId());
        String modeltypeName = filters == null ? null : trimToNull(filters.getModeltypeName());

        List<Object> whereArgs = new ArrayList<>();
        String where = buildWhere(modelTypeId, modeltypeName, whereArgs);
        Long total = jdbcTemplate.queryForObject("select count(1) from CT_MODEL_TYPE mt " + where, Long.class, whereArgs.toArray());

        List<Object> queryArgs = new ArrayList<>(whereArgs);
        queryArgs.add((pageIndex - 1) * pageSize);
        queryArgs.add(pageSize);
        String dataSql = "select "
                + "mt.MODEL_TYPE_ID, "
                + "mt.MODELTYPE_NAME, "
                + "mt.MODELTYPE_NAME_EN, "
                + "mt.ISVALID, "
                + "mt.ICON, "
                + "mt.SORT "
                + "from CT_MODEL_TYPE mt "
                + where
                + " order by mt.SORT nulls last, mt.MODEL_TYPE_ID "
                + "offset ? rows fetch next ? rows only";
        List<ModelTypeDto> list = jdbcTemplate.query(dataSql, (rs, rowNum) -> toDto(rs), queryArgs.toArray());

        return PageInfo.of(pageIndex, pageSize, total == null ? 0 : total, list);
    }

    @Transactional(readOnly = true)
    public ModelTypeDto getDetail(String modelTypeId) {
        return modelTypeRepository.findById(requireText(modelTypeId, "modelTypeId is required"))
                .map(this::toDto)
                .orElseThrow(() -> new WcsException("MODEL_TYPE_NOT_FOUND", "Model type not found: " + modelTypeId));
    }

    @Transactional
    public void create(ModelTypeCreateRequest req) {
        if (req == null) {
            throw new WcsException("MODEL_TYPE_INVALID_REQUEST", "request body is required");
        }
        String modelTypeId = requireText(req.getModelTypeId(), "modelTypeId is required");
        if (modelTypeRepository.existsById(modelTypeId)) {
            throw new WcsException("MODEL_TYPE_EXISTS", "Model type already exists: " + modelTypeId);
        }

        ModelType modelType = new ModelType();
        modelType.setModelTypeId(modelTypeId);
        modelType.setModeltypeName(requireText(req.getModeltypeName(), "modeltypeName is required"));
        modelType.setModeltypeNameEn(trimToNull(req.getModeltypeNameEn()));
        modelType.setIsvalid(validateYesNo(req.getIsvalid()));
        modelType.setIcon(trimToNull(req.getIcon()));
        modelType.setSort(req.getSort());
        modelTypeRepository.save(modelType);
    }

    @Transactional
    public void update(String modelTypeId, ModelTypeUpdateRequest req) {
        if (req == null) {
            throw new WcsException("MODEL_TYPE_INVALID_REQUEST", "request body is required");
        }
        ModelType modelType = modelTypeRepository.findById(requireText(modelTypeId, "modelTypeId is required"))
                .orElseThrow(() -> new WcsException("MODEL_TYPE_NOT_FOUND", "Model type not found: " + modelTypeId));

        if (req.getModeltypeName() != null) {
            modelType.setModeltypeName(requireText(req.getModeltypeName(), "modeltypeName cannot be blank"));
        }
        if (req.getModeltypeNameEn() != null) {
            modelType.setModeltypeNameEn(trimToNull(req.getModeltypeNameEn()));
        }
        if (req.getIsvalid() != null) {
            modelType.setIsvalid(validateYesNo(req.getIsvalid()));
        }
        if (req.getIcon() != null) {
            modelType.setIcon(trimToNull(req.getIcon()));
        }
        if (req.getSort() != null) {
            modelType.setSort(req.getSort());
        }
        modelTypeRepository.save(modelType);
    }

    @Transactional
    public void delete(String modelTypeId) {
        String normalizedId = requireText(modelTypeId, "modelTypeId is required");
        if (!modelTypeRepository.existsById(normalizedId)) {
            throw new WcsException("MODEL_TYPE_NOT_FOUND", "Model type not found: " + normalizedId);
        }

        Long referenced = jdbcTemplate.queryForObject(
                "select count(1) from SM_MODEL_NEW where MODEL_TYPE_ID = ?",
                Long.class,
                normalizedId);
        if (referenced != null && referenced > 0) {
            throw new WcsException("MODEL_TYPE_REFERENCED", "Model type is referenced by models, cannot delete: " + normalizedId);
        }
        modelTypeRepository.deleteById(normalizedId);
    }

    private String buildWhere(String modelTypeId, String modeltypeName, List<Object> args) {
        List<String> clauses = new ArrayList<>();
        if (StringUtils.hasText(modelTypeId)) {
            clauses.add("upper(mt.MODEL_TYPE_ID) like upper(?)");
            args.add("%" + modelTypeId + "%");
        }
        if (StringUtils.hasText(modeltypeName)) {
            clauses.add("(upper(mt.MODELTYPE_NAME) like upper(?) or upper(mt.MODELTYPE_NAME_EN) like upper(?))");
            args.add("%" + modeltypeName + "%");
            args.add("%" + modeltypeName + "%");
        }
        return clauses.isEmpty() ? "" : " where " + String.join(" and ", clauses);
    }

    private ModelTypeDto toDto(ResultSet rs) throws SQLException {
        String modeltypeName = trimToNull(rs.getString("MODELTYPE_NAME"));
        String modeltypeNameEn = trimToNull(rs.getString("MODELTYPE_NAME_EN"));
        return new ModelTypeDto(
                trimToNull(rs.getString("MODEL_TYPE_ID")),
                modeltypeName,
                modeltypeNameEn,
                firstNonBlank(modeltypeName, modeltypeNameEn),
                trimToNull(rs.getString("ISVALID")),
                trimToNull(rs.getString("ICON")),
                getInteger(rs, "SORT"));
    }

    private ModelTypeDto toDto(ModelType modelType) {
        String modeltypeName = trimToNull(modelType.getModeltypeName());
        String modeltypeNameEn = trimToNull(modelType.getModeltypeNameEn());
        return new ModelTypeDto(
                trimToNull(modelType.getModelTypeId()),
                modeltypeName,
                modeltypeNameEn,
                firstNonBlank(modeltypeName, modeltypeNameEn),
                trimToNull(modelType.getIsvalid()),
                trimToNull(modelType.getIcon()),
                modelType.getSort());
    }

    private Integer getInteger(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }

    private String validateYesNo(String value) {
        String normalized = requireText(value, "isvalid is required").toUpperCase();
        if (!YES_NO_VALUES.contains(normalized)) {
            throw new WcsException("MODEL_TYPE_INVALID_VALUE", "isvalid is invalid: " + value);
        }
        return normalized;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("MODEL_TYPE_INVALID_REQUEST", message);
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
}
