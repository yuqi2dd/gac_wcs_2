package com.worldline.wcs.web.system.service;

import com.worldline.wcs.web.system.dto.ModelDto;
import com.worldline.wcs.web.system.dto.ModelFilterDto;
import com.worldline.wcs.web.system.dto.PageInfo;
import com.worldline.wcs.web.system.dto.SearchCommonVO;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ModelService {

    private final JdbcTemplate jdbcTemplate;

    public ModelService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public PageInfo<ModelDto> query(SearchCommonVO<ModelFilterDto> req) {
        int pageIndex = Math.max(1, req == null ? 1 : req.getPageIndex());
        int pageSize = Math.max(0, req == null ? 10 : req.getPageSize());
        if (pageSize == 0) {
            pageSize = 1000;
        }

        ModelFilterDto filters = req == null ? null : req.getFilters();
        String modelId = filters == null ? null : trimToNull(filters.getModelId());
        String modelName = filters == null ? null : trimToNull(filters.getModelName());

        List<Object> whereArgs = new ArrayList<>();
        String where = buildWhere(modelId, modelName, whereArgs);
        Long total = jdbcTemplate.queryForObject("select count(1) from SM_MODEL_NEW m " + where, Long.class, whereArgs.toArray());

        List<Object> queryArgs = new ArrayList<>(whereArgs);
        queryArgs.add((pageIndex - 1) * pageSize);
        queryArgs.add(pageSize);
        List<ModelDto> list = jdbcTemplate.query("""
                select
                    m.MODEL_ID,
                    m.MODEL_TYPE_ID,
                    mt.MODELTYPE_NAME,
                    mt.MODELTYPE_NAME_EN,
                    m.MODEL_NAME,
                    m.MODEL_NAME_ENG,
                    m.MODEL_URL,
                    m.MODEL_KEY,
                    m.ICON,
                    mt.SORT
                from SM_MODEL_NEW m
                left join CT_MODEL_TYPE mt on m.MODEL_TYPE_ID = mt.MODEL_TYPE_ID
                """ + where + """
                order by mt.SORT, m.MODEL_TYPE_ID, m.MODEL_ID
                offset ? rows fetch next ? rows only
                """, (rs, rowNum) -> toDto(rs), queryArgs.toArray());

        return PageInfo.of(pageIndex, pageSize, total == null ? 0 : total, list);
    }

    private String buildWhere(String modelId, String modelName, List<Object> args) {
        List<String> clauses = new ArrayList<>();
        if (StringUtils.hasText(modelId)) {
            clauses.add("upper(m.MODEL_ID) like upper(?)");
            args.add("%" + modelId + "%");
        }
        if (StringUtils.hasText(modelName)) {
            clauses.add("(upper(m.MODEL_NAME) like upper(?) or upper(m.MODEL_NAME_ENG) like upper(?))");
            args.add("%" + modelName + "%");
            args.add("%" + modelName + "%");
        }
        return clauses.isEmpty() ? "" : " where " + String.join(" and ", clauses);
    }

    private ModelDto toDto(ResultSet rs) throws SQLException {
        String modelTypeName = trimToNull(rs.getString("MODELTYPE_NAME"));
        String modelTypeNameEn = trimToNull(rs.getString("MODELTYPE_NAME_EN"));
        return new ModelDto(
                trimToNull(rs.getString("MODEL_ID")),
                trimToNull(rs.getString("MODEL_TYPE_ID")),
                modelTypeName,
                modelTypeNameEn,
                modelTypeName == null ? modelTypeNameEn : modelTypeName,
                trimToNull(rs.getString("MODEL_NAME")),
                trimToNull(rs.getString("MODEL_NAME_ENG")),
                trimToNull(rs.getString("MODEL_URL")),
                trimToNull(rs.getString("MODEL_KEY")),
                trimToNull(rs.getString("ICON")),
                getInteger(rs, "SORT"));
    }

    private Integer getInteger(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
