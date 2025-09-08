package com.elec5619.stockflow.service;

import com.elec5619.stockflow.dto.TenantMemberResp;
import com.elec5619.stockflow.dto.TenantRoleResp;
import com.elec5619.stockflow.entity.Tenant;
import com.elec5619.stockflow.entity.type.Role;

import java.util.List;

public interface TenantService {
    Tenant createTenant(String name, String description, Long ownerUserId);
    void addMember(Long tenantId, String userEmail, Role role);
    void updateMemberRole(Long tenantId, String userEmail, Role newRole);
    void removeMember(Long tenantId, Long userId);
    Tenant getTenantById(Long tenantId);
    List<TenantRoleResp> listTenantRoles(Long userId);
    Tenant updateTenant(Long tenantId, String newName, String newDescription);
    Tenant createTenantForBootstrap(String name, String description, Long ownerUserId);
    List<TenantRoleResp> listTenantRolesForLogin(Long userId);
    List<TenantMemberResp> listMembers(Long tenantId);
}


