package com.merchie.config;

import com.merchie.multitenancy.TenantConnectionProvider;
import com.merchie.multitenancy.TenantIdentifierResolver;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.HashMap;
import java.util.Map;

/**
 * Wires the single JPA persistence unit shared across all tenant databases using
 * Hibernate's DATABASE multi-tenancy. There is deliberately no Spring-managed
 * {@code DataSource} here — connections are supplied per request by
 * {@link TenantConnectionProvider} based on the tenant in {@link com.merchie.multitenancy.TenantContext}.
 *
 * <p>Declaring {@code entityManagerFactory}/{@code transactionManager} and an
 * explicit {@code @EnableJpaRepositories} makes Spring Boot's JPA autoconfiguration
 * back off. The control database is accessed separately via JdbcTemplate and is
 * NOT part of this persistence unit.
 *
 * <p>{@code allow_jdbc_metadata_access=false} + an explicit dialect let the
 * EntityManagerFactory bootstrap without opening a connection (there is no tenant
 * bound at startup).
 */
@Configuration
@EnableJpaRepositories(
        basePackages = "com.merchie.modules",
        entityManagerFactoryRef = "entityManagerFactory",
        transactionManagerRef = "transactionManager")
public class JpaMultiTenancyConfig {

    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(
            TenantConnectionProvider connectionProvider,
            TenantIdentifierResolver tenantIdentifierResolver) {

        LocalContainerEntityManagerFactoryBean emf = new LocalContainerEntityManagerFactoryBean();
        emf.setPersistenceUnitName("tenant");
        emf.setPackagesToScan("com.merchie.modules");
        emf.setJpaVendorAdapter(new HibernateJpaVendorAdapter());

        Map<String, Object> props = new HashMap<>();
        props.put("hibernate.multi_tenant_connection_provider", connectionProvider);
        props.put("hibernate.tenant_identifier_resolver", tenantIdentifierResolver);
        props.put("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
        props.put("hibernate.hbm2ddl.auto", "none");
        props.put("hibernate.boot.allow_jdbc_metadata_access", "false");
        // The EMF is built by hand, so Spring Boot's snake_case naming strategy is not
        // applied. Use Hibernate's own camelCase→snake_case strategy so entity fields map
        // to conventional snake_case columns (matching the Flyway DDL) across all modules.
        props.put("hibernate.physical_naming_strategy",
                "org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy");
        emf.setJpaPropertyMap(props);
        return emf;
    }

    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}
