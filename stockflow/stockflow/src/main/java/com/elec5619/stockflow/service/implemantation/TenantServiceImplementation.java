package com.elec5619.stockflow.service.implemantation;

import com.elec5619.stockflow.dto.TenantRoleResp;
import com.elec5619.stockflow.entity.Access;
import com.elec5619.stockflow.entity.Tenant;
import com.elec5619.stockflow.entity.type.Role;
import com.elec5619.stockflow.repository.AccessRepository;
import com.elec5619.stockflow.repository.TenantRepository;
import com.elec5619.stockflow.repository.UserRepository;
import com.elec5619.stockflow.service.TenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.*;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TenantServiceImplementation implements TenantService {

    private final TenantRepository tenantRepo;
    private final UserRepository userRepo;
    private final AccessRepository accessRepo;
    private final DataSource dataSource;

    private static final java.util.regex.Pattern SAFE_SCHEMA =
            java.util.regex.Pattern.compile("[A-Za-z_][A-Za-z0-9_]{0,62}");

    private String toSchemaName(String tenantId) {
        return "tenant_" + tenantId.trim();
    }

    private String quoteIdent(String ident) {
        return "\"" + ident.replace("\"", "\"\"") + "\"";
    }

    private void ensureSchemaExists(Connection c, String schema) throws SQLException {
        if (!SAFE_SCHEMA.matcher(schema).matches()) {
            throw new SQLException("Invalid schema name: " + schema);
        }
        boolean exists;
        try (PreparedStatement ps = c.prepareStatement(
                "select 1 from pg_namespace where nspname = ?")) {
            ps.setString(1, schema);
            try (ResultSet rs = ps.executeQuery()) { exists = rs.next(); }
        }
        if (!exists) {
            try (Statement st = c.createStatement()) {
                st.execute("create schema " + quoteIdent(schema));
            }
        }
    }

    @Override
    @Transactional
    public Tenant createTenant(String name, String description, Long ownerUserId) {
        var owner = userRepo.findById(ownerUserId).orElseThrow();

        var t = new Tenant();
        t.setName(name);
        t.setDescription(description);
        t = tenantRepo.save(t);

        String schema = toSchemaName(String.valueOf(t.getId()));

        try (Connection c = dataSource.getConnection()) {
            ensureSchemaExists(c, schema);
        } catch (SQLException e) {
            tenantRepo.deleteById(t.getId());
            throw new IllegalStateException("Create schema failed: " + e.getMessage(), e);
        }

        var acc = new Access();
        acc.setUser(owner);
        acc.setTenant(t);
        acc.setRole(Role.OWNER);
        accessRepo.save(acc);

        return t;
    }

    @Override
    @Transactional
    public void addMember(Long tenantId, String userEmail, Role role) {
        if (role == Role.OWNER) {
            throw new IllegalStateException("Owner is the creator and cannot be added.");
        }
        var tenant = tenantRepo.findById(tenantId).orElseThrow();
        String email = userEmail.toLowerCase();
        var user = userRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + email));
        if (accessRepo.existsByTenant_IdAndUser_EmailIgnoreCase(tenantId, email)) {
            throw new IllegalStateException("User already in tenant");
        }
        var acc = new Access();
        acc.setUser(user);
        acc.setTenant(tenant);
        acc.setRole(role); // ADMIN / MEMBER
        accessRepo.save(acc);
    }

    @Override
    @Transactional
    public void updateMemberRole(Long tenantId, String userEmail, Role newRole) {
        String email = userEmail.toLowerCase();
        var acc = accessRepo.findByTenant_IdAndUser_EmailIgnoreCase(tenantId, email)
                .orElseThrow(() -> new IllegalArgumentException("Membership not found: " + email));

        if (acc.getRole() == Role.OWNER) {
            throw new IllegalStateException("Cannot modify OWNER. OWNER is bound to the creator.");
        }

        if (newRole == Role.OWNER) {
            throw new IllegalStateException("Cannot assign OWNER. OWNER is the creator only.");
        }
        if (acc.getRole() != newRole) {
            acc.setRole(newRole); // ADMIN ↔ MEMBER
        }
    }

    @Override
    @Transactional
    public void removeMember(Long tenantId, Long userId) {
        var acc = accessRepo.findByUser_IdAndTenant_Id(userId, tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Membership not found"));
        if (acc.getRole() == Role.OWNER) {
            throw new IllegalStateException("Cannot remove OWNER. OWNER is the creator.");
        }
        accessRepo.delete(acc);
    }


    @Override
    @Transactional(readOnly = true)
    public List<Tenant> listTenantsOfUser(Long userId) {
        return tenantRepo.findAllByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TenantRoleResp> listTenantRoles(Long userId) {
        return accessRepo.findTenantRolesByUserId(userId)
                .stream()
                .map(v -> new TenantRoleResp(v.getTenantId(), v.getRole()))
                .toList();
    }
}

