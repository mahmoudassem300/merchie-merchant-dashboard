package com.merchie.control;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

/**
 * The fixed datasource to the admin-owned <b>control database</b> (merchant
 * accounts + the tenant datasource registry + session token tables). This is the
 * control plane; tenant store data lives in per-tenant databases resolved at
 * runtime (see {@code com.merchie.multitenancy}).
 *
 * <p>Declared explicitly (and {@code @Primary}) so Spring Boot's single-datasource
 * autoconfiguration backs off — the tenant {@code EntityManagerFactory} is wired
 * separately with Hibernate multi-tenancy and uses no Spring-managed datasource.
 * Control access is JdbcTemplate-only to keep it out of the JPA persistence unit.
 */
@Configuration
public class ControlDataSourceConfig {

    @Bean
    @Primary
    public DataSource controlDataSource(
            @Value("${control.datasource.url}") String url,
            @Value("${control.datasource.username}") String username,
            @Value("${control.datasource.password}") String password) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(username);
        config.setPassword(password);
        config.setPoolName("HikariPool-control");
        config.setMaximumPoolSize(5);
        config.setMinimumIdle(1);
        return new HikariDataSource(config);
    }

    @Bean
    public JdbcTemplate controlJdbcTemplate(DataSource controlDataSource) {
        return new JdbcTemplate(controlDataSource);
    }
}
