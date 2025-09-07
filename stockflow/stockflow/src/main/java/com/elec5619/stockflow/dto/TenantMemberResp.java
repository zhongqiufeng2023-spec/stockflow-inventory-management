package com.elec5619.stockflow.dto;

import com.elec5619.stockflow.entity.type.Role;

public record TenantMemberResp(Long userId, String email, String username, Role role) {}
