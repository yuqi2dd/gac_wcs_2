package com.worldline.wcs.base.legacy;

import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;

public class LegacyJdbcTemplate {

    private final JdbcTemplate jdbcTemplate;

    public LegacyJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public static LegacyJdbcTemplate getInstance() {
        return new LegacyJdbcTemplate(LegacyApplicationContextHolder.getBean("primaryJdbcTemplate", JdbcTemplate.class));
    }

    public List<Map<String, Object>> find(LegacySql sql) {
        return jdbcTemplate.queryForList(sql.getText(), sql.getParamsArray());
    }

    public Map<String, Object> findFirst(LegacySql sql) {
        List<Map<String, Object>> rows = find(sql);
        return rows.isEmpty() ? null : rows.getFirst();
    }

    public int findInt(LegacySql sql, int defaultValue) {
        Integer value = jdbcTemplate.queryForObject(sql.getText(), Integer.class, sql.getParamsArray());
        return value == null ? defaultValue : value;
    }

    public int update(LegacySql sql) {
        return jdbcTemplate.update(sql.getText(), sql.getParamsArray());
    }

    public void execute(String sql) {
        jdbcTemplate.execute(sql);
    }
}
