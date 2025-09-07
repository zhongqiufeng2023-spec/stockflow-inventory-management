package com.elec5619.stockflow.dto;


import com.elec5619.stockflow.entity.type.Role;

public record TenantRoleResp(Long tenantId, String tenantName, Role role) {}
