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
import com.elec5619.stockflow.tool.SchemaManager;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TenantServiceImpl implements TenantService {

    private final TenantRepository tenantRepo;
    private final AccessRepository accessRepo;
    private final UserRepository userRepo;
    private final SchemaManager schemaManager;
    private final List<Class<?>> tenantEntities;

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

        Long tenantId = t.getId();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() {
                try {
                    schemaManager.initTenant(tenantId, tenantEntities, false);
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }
            }
        });
        return new TenantResp(t.getId(), t.getName(), t.getDescription());
    }

    @Override
    @Transactional
    public void delete(Long tenantId) {
        var t = tenantRepo.findById(tenantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tenant not found"));
        accessRepo.deleteByTenantId(tenantId);
        try {
            schemaManager.dropTenant(t.getId());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Drop schema failed, tenant id: " + t.getId(), e);
        }
        tenantRepo.deleteById(tenantId);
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

