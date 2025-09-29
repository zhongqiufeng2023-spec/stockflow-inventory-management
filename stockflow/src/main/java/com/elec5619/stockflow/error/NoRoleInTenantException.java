package com.elec5619.stockflow.error;

public class NoRoleInTenantException extends DomainException {
    public NoRoleInTenantException(Long tenantId, Long userId) {
        super(ErrorCode.ACCESS_DENIED, "User has no role in the tenant: user=" + userId + ", tenant=" + tenantId);
    }
}