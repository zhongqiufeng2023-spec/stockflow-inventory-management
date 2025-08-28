package com.elec5619.stockflow.service;

import com.elec5619.stockflow.dto.TenantRoleResp;
import com.elec5619.stockflow.entity.Tenant;
import com.elec5619.stockflow.entity.type.Role;

import java.util.List;

public interface TenantService {
    Tenant createTenant(String name, String description, Long ownerUserId);
    void addMember(Long tenantId, String userEmail, Role role);
    void updateMemberRole(Long tenantId, String userEmail, Role newRole);
    void removeMember(Long tenantId, Long userId);
    List<Tenant> listTenantsOfUser(Long userId);
    List<TenantRoleResp> listTenantRoles(Long userId);
}


