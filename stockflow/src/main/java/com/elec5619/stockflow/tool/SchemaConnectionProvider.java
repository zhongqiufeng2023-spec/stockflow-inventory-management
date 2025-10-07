package com.elec5619.stockflow.tool;

import jakarta.annotation.Nonnull;
import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.regex.Pattern;

@Component
public class SchemaConnectionProvider implements MultiTenantConnectionProvider<String> {

    private final DataSource dataSource;

    private static final Pattern SAFE_SCHEMA = Pattern.compile("[A-Za-z_][A-Za-z0-9_]{0,62}");

    private String pickSchema(String tenantId) throws SQLException {
        if (tenantId == null || tenantId.isBlank()) return "public";
        if ("public".equalsIgnoreCase(tenantId.trim())) return "public";
        String schema = "tenant_" + tenantId.trim();

        if (!SAFE_SCHEMA.matcher(schema).matches()) {
            throw new SQLException("Invalid schema name: " + schema);
        }
        return schema;
    }

    public SchemaConnectionProvider(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Connection getAnyConnection() throws SQLException {
        return dataSource.getConnection();
    }

    @Override
    public void releaseAnyConnection(Connection connection) throws SQLException {
        connection.close();
    }

    @Override
    public Connection getConnection(String tenantIdentifier) throws SQLException {
        Connection c = dataSource.getConnection();
        String schema = pickSchema(tenantIdentifier);
        c.setSchema(schema);
        System.out.println("[MT] switch to schema: " + pickSchema(tenantIdentifier));
        return c;
    }

    @Override
    public void releaseConnection(String tenantIdentifier, Connection connection) throws SQLException {
        try (connection) {
            connection.setSchema("public");
        }
    }

    private String toSearchPath(String schema) {
        String quoted = "\"" + schema.replace("\"", "\"\"") + "\"";
        return quoted + ", public";
    }

    @Override
    public boolean supportsAggressiveRelease() { return false; }

    @Override
    public boolean isUnwrappableAs(Class<?> unwrapType) {
        return unwrapType.isAssignableFrom(getClass())
                || unwrapType.isAssignableFrom(MultiTenantConnectionProvider.class);
    }

    @Override
    public <T> T unwrap(@Nonnull Class<T> unwrapType) {
        return isUnwrappableAs(unwrapType) ? unwrapType.cast(this) : null;
    }
}

