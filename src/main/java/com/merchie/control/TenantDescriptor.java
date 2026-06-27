package com.merchie.control;

/**
 * Connection coordinates for one merchant's (tenant's) database, resolved from
 * the control database's {@code tenant_datasources} registry. {@code dbPassword}
 * holds the encrypted value as read from the registry until
 * {@link TenantRegistryService} decrypts it via {@link SecretCipher}.
 */
public record TenantDescriptor(
        String tenantId,
        String storeSlug,
        String storeName,
        String status,
        String dbHost,
        int dbPort,
        String dbName,
        String dbUsername,
        String dbPassword) {

    public String jdbcUrl() {
        return "jdbc:postgresql://" + dbHost + ":" + dbPort + "/" + dbName;
    }

    public boolean isActive() {
        return "active".equalsIgnoreCase(status);
    }

    public TenantDescriptor withDbPassword(String decrypted) {
        return new TenantDescriptor(tenantId, storeSlug, storeName, status,
                dbHost, dbPort, dbName, dbUsername, decrypted);
    }
}
