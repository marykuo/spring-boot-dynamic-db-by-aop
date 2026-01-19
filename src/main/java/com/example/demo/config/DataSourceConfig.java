package com.example.demo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * Bean name must be EnvironmentEnum.name()
 */
@Configuration
public class DataSourceConfig {

    /**
     * must have one primary datasource
     * @implNote set a default database when no @DataSource is specified
     */
    @Primary
    @Bean
    public DataSource dynamicDataSource() {
        Map<Object, Object> targetDataSources = new HashMap<>();
        targetDataSources.put("TENANT1", dataSourceTenant1());
        targetDataSources.put("TENANT2", dataSourceTenant2());

        DynamicDataSource routingDataSource = new DynamicDataSource();
        // set target data sources
        routingDataSource.setTargetDataSources(targetDataSources);
        // must set default data source
        routingDataSource.setDefaultTargetDataSource(dataSourceTenant2());
        return routingDataSource;
    }

    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dynamicDataSource) {
        return new JdbcTemplate(dynamicDataSource);
    }

    @Bean(name = "TENANT1")
    @ConfigurationProperties(prefix = "datasource.tenant1")
    public DataSource dataSourceTenant1() {
        return DataSourceBuilder.create().build();
    }

    @Bean(name = "TENANT2")
    @ConfigurationProperties(prefix = "datasource.tenant2")
    public DataSource dataSourceTenant2() {
        return DataSourceBuilder.create().build();
    }

}
