package com.elec5619.stockflow.tool;

import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.AvailableSettings;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import javax.sql.DataSource;
import java.sql.*;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

import jakarta.persistence.Table;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.sql.*;
import java.util.*;


@Component
public class SchemaManager {

    private final DataSource dataSource;
    private static final Pattern SAFE_SCHEMA = Pattern.compile("[a-z_][a-z0-9_]{0,62}");

    public SchemaManager(DataSource ds) {
        this.dataSource = Objects.requireNonNull(ds);
    }

    public void initPublic(List<Class<?>> publicEntities, boolean recreate) throws Exception {
        createTablesForSchema("public", publicEntities, false, recreate);
    }

    public void initTenant(long tenantId, List<Class<?>> tenantEntities, boolean recreate) throws Exception {
        String schema = buildSchemaName(tenantId);
        createTablesForSchema(schema, tenantEntities, true, recreate);
    }

    public void dropTenant(long tenantId) throws Exception {
        String schema = buildSchemaName(tenantId);
        Connection c = dataSource.getConnection();
        try (Statement st = c.createStatement()) {
            st.executeUpdate("SET search_path TO public");
            st.executeUpdate("DROP SCHEMA IF EXISTS \"" + schema + "\" CASCADE");
        } finally {
            DataSourceUtils.releaseConnection(c, dataSource);
        }
    }


    private String buildSchemaName(long tenantId) {
        String schema = ("tenant_" + tenantId).toLowerCase(Locale.ROOT);
        if (!SAFE_SCHEMA.matcher(schema).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid schema name: " + schema);
        }
        return schema;
    }

    private void createTablesForSchema(String schema,
                                       List<Class<?>> mappingCandidates,
                                       boolean autoAddPublicRefs,
                                       boolean recreate) throws Exception {

        try (Connection lockConn = dataSource.getConnection()) {
            try (PreparedStatement ps = lockConn.prepareStatement(
                    "select pg_try_advisory_lock(hashtext(?))")) {
                ps.setString(1, "init_schema:" + schema);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && !rs.getBoolean(1)) {
                        throw new IllegalStateException("Another initializer is running for schema: " + schema);
                    }
                }
            }

            try (Statement st = lockConn.createStatement()) {
                if (recreate) {
                    st.executeUpdate("SET search_path TO public");
                    st.executeUpdate("DROP SCHEMA IF EXISTS \"" + schema + "\" CASCADE");
                }
                st.executeUpdate("CREATE SCHEMA IF NOT EXISTS \"" + schema + "\"");
            }

            boolean empty;
            try (PreparedStatement ps = lockConn.prepareStatement(
                    "select 1 from information_schema.tables where table_schema = ? limit 1")) {
                ps.setString(1, schema);
                try (ResultSet rs = ps.executeQuery()) {
                    empty = !rs.next();
                }
            }
            if (recreate) empty = true;

            Set<Class<?>> mapping = new LinkedHashSet<>(mappingCandidates);
            if (autoAddPublicRefs) {
                mapping.addAll(findReferencedPublicEntities(mappingCandidates));
            }

            StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
                    .applySetting(AvailableSettings.JAKARTA_NON_JTA_DATASOURCE, dataSource)
                    .applySetting(AvailableSettings.DEFAULT_SCHEMA, schema)
                    .applySetting(AvailableSettings.HBM2DDL_AUTO, empty ? "create" : "update")
                    .applySetting("hibernate.hbm2ddl.schema_filter_provider", new TenantSchemaFilterProvider(schema))
                    .build();

            try {
                MetadataSources sources = new MetadataSources(registry);
                mapping.forEach(sources::addAnnotatedClass);
                Metadata metadata = sources.getMetadataBuilder().build();

                try (SessionFactory ignored = metadata.buildSessionFactory()) {
                    // no-op
                }
            } finally {
                StandardServiceRegistryBuilder.destroy(registry);
            }

            // 6) 释放锁（同一连接上）
            try (PreparedStatement ps = lockConn.prepareStatement(
                    "select pg_advisory_unlock(hashtext(?))")) {
                ps.setString(1, "init_schema:" + schema);
                ps.execute();
            }
        }
    }


    private Set<Class<?>> findReferencedPublicEntities(Collection<Class<?>> entities) {
        Set<Class<?>> result = new LinkedHashSet<>();
        for (Class<?> clz : entities) {
            for (Field f : clz.getDeclaredFields()) {
                boolean isRel = f.isAnnotationPresent(ManyToOne.class) || f.isAnnotationPresent(OneToOne.class);
                if (!isRel) continue;

                maybeAddPublicEntity(f.getType(), result);

                if (Collection.class.isAssignableFrom(f.getType()) && f.getGenericType() instanceof ParameterizedType pt) {
                    Type arg = pt.getActualTypeArguments()[0];
                    if (arg instanceof Class<?> cArg) maybeAddPublicEntity(cArg, result);
                }
            }
        }
        return result;
    }

    private void maybeAddPublicEntity(Class<?> type, Set<Class<?>> out) {
        Table table = type.getAnnotation(Table.class);
        if (table != null && "public".equalsIgnoreCase(table.schema())) {
            out.add(type);
        }
    }

    private boolean schemaHasAnyTable(Connection c, String schema) throws SQLException {
        String sql = "select 1 from information_schema.tables where table_schema = ? limit 1";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, schema);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}


