package com.elec5619.stockflow.repository;

import com.elec5619.stockflow.entity.type.Role;

public interface TenantRoleView {
    Long getTenantId();
    Role getRole();
}
