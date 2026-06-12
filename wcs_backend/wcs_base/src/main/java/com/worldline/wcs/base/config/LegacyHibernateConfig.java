package com.worldline.wcs.base.config;

import com.worldline.wcs.base.legacy.LegacyHibernateTemplate;
import java.io.IOException;
import java.util.Properties;
import javax.sql.DataSource;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.orm.hibernate5.HibernateTransactionManager;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@ConditionalOnProperty(prefix = "wcs.hibernate", name = "enabled", havingValue = "true")
@EnableConfigurationProperties(LegacyHibernateProperties.class)
public class LegacyHibernateConfig {

    @Bean
    public LocalSessionFactoryBean legacySessionFactory(
            @Qualifier("primaryDataSource") DataSource dataSource,
            LegacyHibernateProperties properties,
            ResourcePatternResolver resourcePatternResolver) throws IOException {
        LocalSessionFactoryBean factoryBean = new LocalSessionFactoryBean();
        factoryBean.setDataSource(dataSource);
        factoryBean.setMappingLocations(resolveMappings(properties, resourcePatternResolver));
        factoryBean.setHibernateProperties(hibernateProperties(properties));
        return factoryBean;
    }

    @Bean
    public PlatformTransactionManager legacyHibernateTransactionManager(
            @Qualifier("legacySessionFactory") SessionFactory sessionFactory) {
        return new HibernateTransactionManager(sessionFactory);
    }

    @Bean
    public LegacyHibernateTemplate legacyHibernateTemplate(
            @Qualifier("legacySessionFactory") SessionFactory sessionFactory) {
        return new LegacyHibernateTemplate(sessionFactory);
    }

    private Resource[] resolveMappings(
            LegacyHibernateProperties properties,
            ResourcePatternResolver resourcePatternResolver) throws IOException {
        return properties.getMappingLocations().stream()
                .flatMap(location -> {
                    try {
                        return java.util.Arrays.stream(resourcePatternResolver.getResources(location));
                    } catch (IOException ex) {
                        throw new IllegalStateException("Failed to resolve hbm mapping location: " + location, ex);
                    }
                })
                .toArray(Resource[]::new);
    }

    private Properties hibernateProperties(LegacyHibernateProperties properties) {
        Properties hibernateProperties = new Properties();
        hibernateProperties.put("hibernate.dialect", properties.getDialect());
        hibernateProperties.put("hibernate.show_sql", Boolean.toString(properties.isShowSql()));
        hibernateProperties.put("hibernate.jdbc.fetch_size", Integer.toString(properties.getJdbcFetchSize()));
        hibernateProperties.put("hibernate.jdbc.batch_size", Integer.toString(properties.getJdbcBatchSize()));
        hibernateProperties.put("hibernate.cache.use_second_level_cache", "false");
        return hibernateProperties;
    }
}
