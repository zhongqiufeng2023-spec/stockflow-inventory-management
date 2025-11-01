package com.elec5619.stockflow.config;

import com.elec5619.stockflow.dto.TenantReq;
import com.elec5619.stockflow.entity.Access;
import com.elec5619.stockflow.entity.Tenant;
import com.elec5619.stockflow.entity.User;
import com.elec5619.stockflow.repository.TenantRepository;
import com.elec5619.stockflow.repository.UserRepository;
import com.elec5619.stockflow.service.TenantService;
import com.elec5619.stockflow.tool.SchemaManager;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import java.util.stream.Collectors;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private static final String DEMO_USER_EMAIL = "demo@example.com";
    private static final String DEMO_USER_NAME = "Demo User";
    private static final String DEMO_USER_PASSWORD = "demo123";
    private static final String TENANT_1_NAME = "Demo Tenant 1";
    private static final String TENANT_2_NAME = "Demo Tenant 2";

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final TenantService tenantService;
    private final PasswordEncoder passwordEncoder;
    private final DataSource dataSource;
    private final SchemaManager schemaManager;

    @Bean
    @Order(2)
    ApplicationRunner initializeDemoData() {
        return args -> {
            try {
                schemaManager.initPublic(List.of(User.class, Tenant.class, Access.class), false);
            } catch (Exception e) {
                throw new RuntimeException("Failed to initialize public schema", e);
            }
            
            if (userRepository.findByEmail(DEMO_USER_EMAIL).isPresent()) {
                return;
            }

            User demoUser = createDemoUser();

            tenantService.createOne(demoUser.getId(), new TenantReq(TENANT_1_NAME, "First demo tenant"));
            Thread.sleep(1000);

            tenantService.createOne(demoUser.getId(), new TenantReq(TENANT_2_NAME, "Second demo tenant"));
            Thread.sleep(1000);

            var userTenants = tenantRepository.findAllByUserId(demoUser.getId());
            Long firstTenantId = userTenants.stream()
                    .map(tenant -> tenant.getId())
                    .min(Long::compareTo)
                    .orElse(null);
            
            if (firstTenantId != null) {
                loadTestDataToTenant(firstTenantId);
            }
        };
    }

    @Transactional
    protected User createDemoUser() {
        User user = new User();
        user.setName(DEMO_USER_NAME);
        user.setEmail(DEMO_USER_EMAIL);
        user.setHashedPassword(passwordEncoder.encode(DEMO_USER_PASSWORD));
        return userRepository.save(user);
    }

    private void loadTestDataToTenant(Long tenantId) {
        try {
            String schemaName = "tenant_" + tenantId;

            ClassPathResource resource = new ClassPathResource("test_data.txt");
            if (!resource.exists()) {
                return;
            }

            String sqlContent;
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
                sqlContent = reader.lines().collect(Collectors.joining("\n"));
            }

            sqlContent = sqlContent.replaceFirst("SET search_path TO \"tenant_1\";", 
                    "SET search_path TO \"" + schemaName + "\";");

            try (Connection connection = dataSource.getConnection()) {
                connection.setAutoCommit(false);
                
                try (Statement statement = connection.createStatement()) {
                    statement.execute("SET search_path TO \"" + schemaName + "\"");

                    String[] statements = sqlContent.split(";(?=\\s*(?:INSERT|SELECT|UPDATE|DELETE|CREATE|DROP|ALTER|SET|DO|--))", 
                            java.util.regex.Pattern.MULTILINE);
                    
                    for (String sql : statements) {
                        sql = sql.trim();
                        if (!sql.isEmpty() && !sql.startsWith("--")) {
                            try {
                                if (!sql.trim().toUpperCase().startsWith("SELECT")) {
                                    statement.execute(sql);
                                }
                            } catch (Exception e) {
                            }
                        }
                    }
                    
                    connection.commit();
                } catch (Exception e) {
                    connection.rollback();
                    throw e;
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to load test data", e);
        }
    }
}

