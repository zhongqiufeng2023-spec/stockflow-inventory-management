package com.elec5619.stockflow.config;

import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;
import org.springframework.boot.autoconfigure.orm.jpa.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MultiTenantHibernateConfig {

    @Bean
    public HibernatePropertiesCustomizer hibernatePropertiesCustomizer(
            MultiTenantConnectionProvider<?> connectionProvider,
            CurrentTenantIdentifierResolver<?> tenantResolver
    ) {
        return props -> {
            props.put("hibernate.multiTenancy", "SCHEMA");
            props.put("hibernate.multi_tenant_connection_provider", connectionProvider);
            props.put("hibernate.tenant_identifier_resolver", tenantResolver);
        };
    }
}