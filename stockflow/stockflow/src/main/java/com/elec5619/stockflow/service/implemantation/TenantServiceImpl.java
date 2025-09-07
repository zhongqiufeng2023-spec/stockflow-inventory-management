package com.elec5619.stockflow.service.implemantation;

import com.elec5619.stockflow.dto.TenantMemberResp;
import com.elec5619.stockflow.dto.TenantRoleResp;
import com.elec5619.stockflow.entity.Access;
import com.elec5619.stockflow.entity.Tenant;
import com.elec5619.stockflow.entity.type.Role;
import com.elec5619.stockflow.repository.AccessRepository;
import com.elec5619.stockflow.repository.TenantRepository;
import com.elec5619.stockflow.repository.UserRepository;
import com.elec5619.stockflow.service.TenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TenantServiceImpl implements TenantService {

    private final TenantRepository tenantRepo;
    private final UserRepository userRepo;
    private final AccessRepository accessRepo;

    @Override
    @PreAuthorize("@accessGuard.isSelf(#ownerUserId)")
    @Transactional
    public Tenant createTenant(String name, String description, Long ownerUserId) {
        Objects.requireNonNull(ownerUserId, "ownerUserId");
        String tName = Objects.requireNonNull(name, "name").strip();

        var owner = userRepo.findById(ownerUserId)
                .orElseThrow(() -> new NoSuchElementException("Owner user not found: " + ownerUserId));

        var t = new Tenant();
        t.setName(tName);
        t.setDescription(description);
        t = tenantRepo.saveAndFlush(t);

        var acc = new Access();
        acc.setTenant(t);
        acc.setUser(owner);
        acc.setRole(Role.OWNER);

        accessRepo.saveAndFlush(acc);
        return t;
    }

    @Override
    @PreAuthorize("@accessGuard.hasTenant(#tenantId) and hasRole('OWNER')")
    @Transactional
    public void addMember(Long tenantId, String userEmail, Role role) {
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(role, "role");
        if (role == Role.OWNER) {
            throw new IllegalArgumentException("Owner is the creator and cannot be added.");
        }
        String email = Objects.requireNonNull(userEmail, "userEmail").strip().toLowerCase(Locale.ROOT);

        var tenant = tenantRepo.findById(tenantId)
                .orElseThrow(() -> new NoSuchElementException("Tenant not found: " + tenantId));

        var user = userRepo.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + email));

        if (accessRepo.existsByTenant_IdAndUser_EmailIgnoreCase(tenantId, email)) {
            throw new IllegalStateException("User already in tenant");
        }

        var acc = new Access();
        acc.setUser(user);
        acc.setTenant(tenant);
        acc.setRole(role);

        try {
            accessRepo.saveAndFlush(acc);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("User already in tenant", e);
        }
    }

    @Override
    @PreAuthorize("@accessGuard.hasTenant(#tenantId) and hasRole('OWNER')")
    @Transactional
    public void updateMemberRole(Long tenantId, String userEmail, Role newRole) {
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(newRole, "newRole");
        if (newRole == Role.OWNER) {
            throw new IllegalArgumentException("Cannot assign OWNER role.");
        }
        String email = Objects.requireNonNull(userEmail, "userEmail").strip().toLowerCase(Locale.ROOT);

        var acc = accessRepo.findByTenant_IdAndUser_EmailIgnoreCase(tenantId, email)
                .orElseThrow(() -> new NoSuchElementException("Membership not found for user: " + email));

        if (acc.getRole() == Role.OWNER) {
            throw new IllegalStateException("Cannot modify OWNER role.");
        }
        acc.setRole(newRole);
        accessRepo.save(acc);
    }

    @Override
    @PreAuthorize("@accessGuard.hasTenant(#tenantId) and hasRole('OWNER')")
    @Transactional
    public void removeMember(Long tenantId, Long userId) {
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(userId, "userId");

        var acc = accessRepo.findByTenant_IdAndUser_Id(tenantId, userId)
                .orElseThrow(() -> new NoSuchElementException("Membership not found for userId: " + userId));

        if (acc.getRole() == Role.OWNER) {
            throw new IllegalStateException("Cannot remove OWNER.");
        }
        accessRepo.delete(acc);
    }

    @Override
    @PreAuthorize("@accessGuard.hasTenant(#tenantId)") // 只要当前JWT的tid==tenantId即可
    @Transactional(readOnly = true)
    public List<TenantMemberResp> listMembers(Long tenantId) {
        Objects.requireNonNull(tenantId, "tenantId");
        return accessRepo.findMembersByTenantId(tenantId);
    }

    @Override
    @PreAuthorize("@accessGuard.hasTenant(#tenantId)")
    public Tenant getTenantById(Long tenantId) {
        Objects.requireNonNull(tenantId, "tenantId");
        return tenantRepo.findById(tenantId)
                .orElseThrow(() -> new NoSuchElementException("Tenant not found: " + tenantId));
    }

    @Override
    @PreAuthorize("@accessGuard.isSelf(#userId)")
    public List<TenantRoleResp> listTenantRoles(Long userId) {
        Objects.requireNonNull(userId, "userId");
        return accessRepo.findTenantRolesByUserId(userId);
    }

    @Override
    @PreAuthorize("@accessGuard.hasTenant(#tenantId) and hasRole('OWNER')")
    @Transactional
    public Tenant updateTenant(Long tenantId, String newName, String newDescription) {
        Objects.requireNonNull(tenantId, "tenantId");

        var t = tenantRepo.findById(tenantId)
                .orElseThrow(() -> new NoSuchElementException("Tenant not found: " + tenantId));

        if (newName != null) {
            String name = newName.strip();
            if (name.isEmpty()) {
                throw new IllegalArgumentException("Tenant name cannot be blank");
            }
            t.setName(name);
        }
        if (newDescription != null) {
            t.setDescription(newDescription);
        }

        try {
            return tenantRepo.saveAndFlush(t);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            throw new IllegalStateException("Tenant name already exists: " + newName, e);
        }
    }

    @Override
    @PreAuthorize("permitAll()")
    @Transactional
    public Tenant createTenantForBootstrap(String name, String description, Long ownerUserId) {
        return createTenant(name, description, ownerUserId);
    }

    @Override
    @PreAuthorize("permitAll()")
    public List<TenantRoleResp> listTenantRolesForLogin(Long userId) {
        Objects.requireNonNull(userId, "userId");
        return accessRepo.findTenantRolesByUserId(userId);
    }
}

