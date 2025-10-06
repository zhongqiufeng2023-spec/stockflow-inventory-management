package com.elec5619.stockflow.error;

public class UserAlreadyInTenantException extends DomainException {
    public UserAlreadyInTenantException(Long tenantId, Long userId) {
        super(ErrorCode.CONFLICT, "User already in the tenant: tenant=" + tenantId + ", user=" + userId);
    }
}