package com.example.demo.service;

import com.example.demo.config.DataSource;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/**
 * configure different datasource by @DataSource annotation on class or method level
 */
@Service
@RequiredArgsConstructor
public class DemoService {
    private final JdbcTemplate jdbcTemplate;

    /**
     * Get current database name (always from TENANT1)
     */
    @DataSource("TENANT1")
    public String getCurrentDatabase() {
        return jdbcTemplate.queryForObject(
                "SELECT current_database()",
                String.class
        );
    }

    /**
     * Get current user (always from TENANT2)
     */
    @DataSource("TENANT2")
    public String getCurrentUser() {
        return jdbcTemplate.queryForObject(
                "SELECT current_user",
                String.class
        );
    }

}
