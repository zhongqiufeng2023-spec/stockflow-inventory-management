package com.elec5619.stockflow.service.implemantation;

import com.elec5619.stockflow.dto.TenantReq;
import com.elec5619.stockflow.dto.TenantResp;
import com.elec5619.stockflow.entity.Tenant;
import com.elec5619.stockflow.entity.User;
import com.elec5619.stockflow.entity.Access;
import com.elec5619.stockflow.entity.type.Role;
import com.elec5619.stockflow.repository.AccessRepository;
import com.elec5619.stockflow.repository.TenantRepository;
import com.elec5619.stockflow.repository.UserRepository;
import com.elec5619.stockflow.service.TenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TenantServiceImpl implements TenantService {

    private final TenantRepository tenantRepo;
    private final AccessRepository accessRepo;
    private final UserRepository userRepo;
    private final DataSource dataSource;

    @Override
    public TenantResp get(Long tenantId) {
        Tenant t = tenantRepo.findById(tenantId)
                .orElseThrow(() -> notFound("Tenant not found: " + tenantId));
        return toResp(t);
    }


    @Override
    @Transactional
    public TenantResp update(Long tenantId, TenantReq req) {
        Tenant t = tenantRepo.findById(tenantId)
                .orElseThrow(() -> notFound("Tenant not found: " + tenantId));


        String nextName = req.name() != null ? req.name().trim() : t.getName();
        String nextDesc = req.description() != null ? req.description() : t.getDescription();

        validate(nextName, nextDesc);

        t.setName(nextName);
        t.setDescription(nextDesc);
        return toResp(t);
    }

    @Override
    @Transactional
    public TenantResp createOne(Long userId, TenantReq req) {
        final String name = Optional.ofNullable(req.name()).map(String::trim).orElse("");
        final String description = Optional.ofNullable(req.description()).orElse("");
        validate(name, description);

        User owner = userRepo.findById(userId)
                .orElseThrow(() -> notFound("User not found: " + userId));

        Tenant t = new Tenant();
        t.setName(name);
        t.setDescription(description);
        t = tenantRepo.save(t);

        Access acc = new Access();
        acc.setTenant(t);
        acc.setUser(owner);
        acc.setRole(Role.OWNER);
        accessRepo.save(acc);

        return new TenantResp(t.getId(), t.getName(), t.getDescription());
    }

    @Override
    @Transactional
    public void delete(Long tenantId) {
        var t = tenantRepo.findById(tenantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tenant not found"));
        dropTenantSchema(tenantId);

        accessRepo.deleteByTenantId(tenantId);
        tenantRepo.deleteById(tenantId);
    }

    private static final Pattern SAFE_SCHEMA = Pattern.compile("[A-Za-z_][A-Za-z0-9_]{0,62}");

    private static String buildSchemaName(long tenantId) {
        String schema = "tenant_" + tenantId;
        if (!SAFE_SCHEMA.matcher(schema).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid schema name: " + schema);
        }
        return schema;
    }

    private void dropTenantSchema(long tenantId) {
        String schema = buildSchemaName(tenantId);
        try (Connection c = dataSource.getConnection();
             Statement st = c.createStatement()) {

            st.execute("SET LOCAL search_path = pg_catalog");
            st.execute("SET LOCAL lock_timeout = '5s'");
            st.execute("SET LOCAL statement_timeout = '30s'");

            st.execute("DROP SCHEMA IF EXISTS " + quoteIdent(schema) + " CASCADE");

        } catch (SQLException e) {
            String state = e.getSQLState();
            if ("55P03".equals(state) || "57014".equals(state)) {
                throw new ResponseStatusException(HttpStatus.LOCKED, "Tenant is busy; try again later", e);
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to drop tenant schema", e);
        }
    }

    private static String quoteIdent(String ident) {
        return "\"" + ident.replace("\"", "\"\"") + "\"";
    }


    private static TenantResp toResp(Tenant t) {
        return new TenantResp(t.getId(), safeTrim(t.getName()), t.getDescription() == null ? "" : t.getDescription());
    }

    private static void validate(String name, String description) {
        if (name == null || name.trim().isEmpty()) {
            throw unprocessable("Tenant name is required");
        }
        if (name.trim().length() > 120) {
            throw unprocessable("Tenant name is too long (max 120)");
        }
        if (description != null && description.length() > 4000) {
            throw unprocessable("Description is too long (max 4000)");
        }
    }

    private static String safeTrim(String s) { return s == null ? "" : s.trim(); }

    private static ResponseStatusException notFound(String msg) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, msg);
    }

    private static ResponseStatusException unprocessable(String msg) {
        return new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, msg);
    }

}

