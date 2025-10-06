package com.elec5619.stockflow.error;

public class TenantNotFoundException extends DomainException {
    public TenantNotFoundException(Long tenantId) {
        super(ErrorCode.NOT_FOUND, "Tenant not found: " + tenantId);
    }
}