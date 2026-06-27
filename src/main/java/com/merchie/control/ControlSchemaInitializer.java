package com.merchie.control;

import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

/**
 * Dev-only bootstrap for the control database: applies the control schema with
 * Flyway, then seeds a demo merchant so the auth flow is testable end to end
 * without the separate admin project. Active only under the {@code dev} profile;
 * in production the admin project owns and migrates the control database.
 *
 * <p>The demo store points at a {@code merchant_demo} database on localhost; the
 * stored password is plaintext (decrypted as-is when {@code app.tenant.secret} is
 * blank, the local-dev default — see {@link SecretCipher}).
 */
@Component
@Profile("dev")
public class ControlSchemaInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ControlSchemaInitializer.class);

    private static final String DEMO_TENANT_ID = "11111111-1111-1111-1111-111111111111";
    private static final String DEMO_ACCOUNT_ID = "22222222-2222-2222-2222-222222222222";
    private static final String DEMO_EMAIL = "owner@demo.test";
    private static final String DEMO_PASSWORD = "password123";

    private final DataSource controlDataSource;
    private final JdbcTemplate controlJdbcTemplate;
    private final PasswordEncoder passwordEncoder;
    private final String demoTenantDbUser;
    private final String demoTenantDbPassword;

    public ControlSchemaInitializer(DataSource controlDataSource,
                                    JdbcTemplate controlJdbcTemplate,
                                    PasswordEncoder passwordEncoder,
                                    @Value("${control.datasource.username}") String demoTenantDbUser,
                                    @Value("${control.datasource.password}") String demoTenantDbPassword) {
        this.controlDataSource = controlDataSource;
        this.controlJdbcTemplate = controlJdbcTemplate;
        this.passwordEncoder = passwordEncoder;
        // In local dev the demo tenant DB lives on the same Postgres as the control DB,
        // so reuse those credentials instead of hardcoding postgres/postgres.
        this.demoTenantDbUser = demoTenantDbUser;
        this.demoTenantDbPassword = demoTenantDbPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        Flyway.configure()
                .dataSource(controlDataSource)
                .locations("classpath:db/migration/control")
                .baselineOnMigrate(true)
                .load()
                .migrate();
        seedDemoMerchant();
    }

    private void seedDemoMerchant() {
        controlJdbcTemplate.update("""
                INSERT INTO tenant_datasources
                    (tenant_id, store_slug, store_name, status, db_host, db_port, db_name, db_username, db_password_enc)
                VALUES (?::uuid, 'demo', 'Demo Store', 'active', 'localhost', 5432, 'merchant_demo', ?, ?)
                ON CONFLICT (tenant_id) DO NOTHING
                """, DEMO_TENANT_ID, demoTenantDbUser, demoTenantDbPassword);

        int inserted = controlJdbcTemplate.update("""
                INSERT INTO merchant_accounts
                    (id, email, password_hash, full_name, role, store_slug, tenant_id, status)
                VALUES (?::uuid, ?, ?, 'Demo Owner', 'OWNER', 'demo', ?::uuid, 'active')
                ON CONFLICT (email, store_slug) DO NOTHING
                """, DEMO_ACCOUNT_ID, DEMO_EMAIL, passwordEncoder.encode(DEMO_PASSWORD), DEMO_TENANT_ID);

        if (inserted > 0) {
            log.info("Seeded demo merchant: {} / {} (store 'demo')", DEMO_EMAIL, DEMO_PASSWORD);
        }
    }
}
