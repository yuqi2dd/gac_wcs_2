package com.worldline.wcs.base.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * 多数据源配置，按业务库、归档库和主数据库分别暴露 DataSource、JdbcTemplate 和事务管理器。
 */
@Configuration
@EnableConfigurationProperties(WcsDataSourceProperties.class)
public class DataSourceConfig {

    @Bean
    @Primary
    public DataSource primaryDataSource(WcsDataSourceProperties properties) {
        return dataSource("wcs-primary", properties.getPrimary());
    }

    @Bean
    public DataSource archiveDataSource(WcsDataSourceProperties properties) {
        return dataSource("wcs-archive", properties.getArchive());
    }

    @Bean
    public DataSource wcsMdDataSource(WcsDataSourceProperties properties) {
        return dataSource("wcs-md", properties.getWcsMd());
    }

    @Bean
    public DataSource wcsMdArchiveDataSource(WcsDataSourceProperties properties) {
        return dataSource("wcs-md-archive", properties.getWcsMdArchive());
    }

    @Bean
    @Primary
    public JdbcTemplate primaryJdbcTemplate(@Qualifier("primaryDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean
    public JdbcTemplate archiveJdbcTemplate(@Qualifier("archiveDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean
    public JdbcTemplate wcsMdJdbcTemplate(@Qualifier("wcsMdDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean
    public JdbcTemplate wcsMdArchiveJdbcTemplate(@Qualifier("wcsMdArchiveDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean
    public PlatformTransactionManager primaryTransactionManager(
            @Qualifier("primaryDataSource") DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    @Bean
    public PlatformTransactionManager archiveTransactionManager(
            @Qualifier("archiveDataSource") DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    @Bean
    public PlatformTransactionManager wcsMdTransactionManager(
            @Qualifier("wcsMdDataSource") DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    @Bean
    public PlatformTransactionManager wcsMdArchiveTransactionManager(
            @Qualifier("wcsMdArchiveDataSource") DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    private static DataSource dataSource(String defaultPoolName, WcsDataSourceProperties.Database database) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(database.getJdbcUrl());
        config.setUsername(database.getUsername());
        config.setPassword(database.getPassword());
        config.setDriverClassName(database.getDriverClassName());
        config.setMaximumPoolSize(database.getMaximumPoolSize());
        config.setMinimumIdle(database.getMinimumIdle());
        config.setInitializationFailTimeout(database.getInitializationFailTimeout());
        config.setPoolName(database.getPoolName() == null ? defaultPoolName : database.getPoolName());
        config.setAutoCommit(false);
        return new HikariDataSource(config);
    }
}
