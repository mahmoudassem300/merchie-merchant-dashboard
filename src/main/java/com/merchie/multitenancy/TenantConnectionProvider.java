package com.merchie.multitenancy;

import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Hands Hibernate a JDBC connection from the correct merchant database for the
 * current tenant (DATABASE multi-tenancy). Connections come from per-tenant pools
 * managed by {@link TenantDataSourceProvider}.
 */
@Component
public class TenantConnectionProvider implements MultiTenantConnectionProvider<String> {

    private final TenantDataSourceProvider dataSourceProvider;

    public TenantConnectionProvider(TenantDataSourceProvider dataSourceProvider) {
        this.dataSourceProvider = dataSourceProvider;
    }

    @Override
    public Connection getAnyConnection() throws SQLException {
        String tenant = TenantContext.getTenant();
        if (tenant == null) {
            throw new SQLException("No tenant bound; cannot provide a connection outside a tenant context");
        }
        return getConnection(tenant);
    }

    @Override
    public void releaseAnyConnection(Connection connection) throws SQLException {
        connection.close();
    }

    @Override
    public Connection getConnection(String tenantIdentifier) throws SQLException {
        if (TenantIdentifierResolver.UNRESOLVED.equals(tenantIdentifier)) {
            throw new SQLException("No tenant bound; refusing to open a connection for the unresolved tenant");
        }
        DataSource dataSource = dataSourceProvider.getDataSource(tenantIdentifier);
        return dataSource.getConnection();
    }

    @Override
    public void releaseConnection(String tenantIdentifier, Connection connection) throws SQLException {
        connection.close();
    }

    @Override
    public boolean supportsAggressiveRelease() {
        return false;
    }

    @Override
    public boolean isUnwrappableAs(Class<?> unwrapType) {
        return false;
    }

    @Override
    public <T> T unwrap(Class<T> unwrapType) {
        return null;
    }
}
