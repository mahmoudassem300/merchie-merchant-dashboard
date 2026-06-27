package com.merchie.multitenancy;

import com.merchie.control.TenantDescriptor;
import com.merchie.control.TenantRegistryService;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.flywaydb.core.Flyway;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lazily builds and caches one Hikari connection pool per tenant database, using
 * the per-tenant credentials resolved from the control registry. On first build
 * it runs the tenant Flyway migrations so each merchant DB tracks the dashboard's
 * schema version.
 */
@Component
public class TenantDataSourceProvider {

    private static final String TENANT_MIGRATIONS = "classpath:db/migration/tenant";

    private final TenantRegistryService registry;
    private final ConcurrentHashMap<String, HikariDataSource> pools = new ConcurrentHashMap<>();

    public TenantDataSourceProvider(TenantRegistryService registry) {
        this.registry = registry;
    }

    public DataSource getDataSource(String tenantId) {
        return pools.computeIfAbsent(tenantId, this::build);
    }

    private HikariDataSource build(String tenantId) {
        TenantDescriptor d = registry.resolveByTenantId(tenantId);
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(d.jdbcUrl());
        config.setUsername(d.dbUsername());
        config.setPassword(d.dbPassword());
        config.setPoolName("HikariPool-tenant-" + d.storeSlug());
        config.setMaximumPoolSize(5);
        config.setMinimumIdle(0);
        HikariDataSource dataSource = new HikariDataSource(config);
        migrate(dataSource);
        return dataSource;
    }

    private void migrate(DataSource dataSource) {
        Flyway.configure()
                .dataSource(dataSource)
                .locations(TENANT_MIGRATIONS)
                .baselineOnMigrate(true)
                .load()
                .migrate();
    }

    /** Drop a tenant's cached pool (e.g. after suspension or credential rotation). */
    public void evict(String tenantId) {
        HikariDataSource removed = pools.remove(tenantId);
        if (removed != null) {
            removed.close();
        }
    }
}
