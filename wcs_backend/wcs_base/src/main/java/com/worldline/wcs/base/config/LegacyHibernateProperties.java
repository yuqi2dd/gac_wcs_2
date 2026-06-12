package com.worldline.wcs.base.config;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "wcs.hibernate")
public class LegacyHibernateProperties {

    private boolean enabled;
    private List<String> mappingLocations = new ArrayList<>();
    private String dialect = "org.hibernate.dialect.OracleDialect";
    private boolean showSql;
    private int jdbcFetchSize = 50;
    private int jdbcBatchSize = 50;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public List<String> getMappingLocations() {
        return mappingLocations;
    }

    public void setMappingLocations(List<String> mappingLocations) {
        this.mappingLocations = mappingLocations;
    }

    public String getDialect() {
        return dialect;
    }

    public void setDialect(String dialect) {
        this.dialect = dialect;
    }

    public boolean isShowSql() {
        return showSql;
    }

    public void setShowSql(boolean showSql) {
        this.showSql = showSql;
    }

    public int getJdbcFetchSize() {
        return jdbcFetchSize;
    }

    public void setJdbcFetchSize(int jdbcFetchSize) {
        this.jdbcFetchSize = jdbcFetchSize;
    }

    public int getJdbcBatchSize() {
        return jdbcBatchSize;
    }

    public void setJdbcBatchSize(int jdbcBatchSize) {
        this.jdbcBatchSize = jdbcBatchSize;
    }
}
