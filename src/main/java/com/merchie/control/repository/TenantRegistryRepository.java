package com.merchie.control.repository;

import com.merchie.control.TenantDescriptor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Reads the tenant datasource registry from the control database. The returned
 * {@link TenantDescriptor#dbPassword()} is still encrypted; callers go through
 * {@code TenantRegistryService} which decrypts and caches.
 */
@Repository
public class TenantRegistryRepository {

    private static final RowMapper<TenantDescriptor> MAPPER = (rs, n) -> new TenantDescriptor(
            rs.getString("tenant_id"),
            rs.getString("store_slug"),
            rs.getString("store_name"),
            rs.getString("status"),
            rs.getString("db_host"),
            rs.getInt("db_port"),
            rs.getString("db_name"),
            rs.getString("db_username"),
            rs.getString("db_password_enc"));

    private static final String SELECT = """
            SELECT tenant_id, store_slug, store_name, status,
                   db_host, db_port, db_name, db_username, db_password_enc
            FROM tenant_datasources
            """;

    private final JdbcTemplate jdbc;

    public TenantRegistryRepository(JdbcTemplate controlJdbcTemplate) {
        this.jdbc = controlJdbcTemplate;
    }

    public Optional<TenantDescriptor> findByStoreSlug(String storeSlug) {
        return jdbc.query(SELECT + "WHERE store_slug = ?", MAPPER, storeSlug).stream().findFirst();
    }

    public Optional<TenantDescriptor> findByTenantId(String tenantId) {
        return jdbc.query(SELECT + "WHERE tenant_id = ?::uuid", MAPPER, tenantId).stream().findFirst();
    }
}
