package com.elec5619.stockflow.config;

import com.elec5619.stockflow.entity.*;
import com.elec5619.stockflow.tool.SchemaManager;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class TenantSchemaConfig {

    @Bean
    public List<Class<?>> tenantEntities() {
        return List.of(
                Product.class, Inventory.class, OrderItem.class, SalesOrder.class, StockLedger.class, OrderStatusHistory.class
        );
    }

    @Bean
    public List<Class<?>> publicEntities() {
        return List.of(
                User.class,
                Tenant.class,
                Access.class
        );
    }

    @Bean
    ApplicationRunner initPublic(SchemaManager sm, List<Class<?>> publicEntities) {
        return args -> sm.initPublic(publicEntities, false);
    }
}

