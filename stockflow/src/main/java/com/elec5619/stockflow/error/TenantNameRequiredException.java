package com.elec5619.stockflow.error;

public class TenantNameRequiredException extends DomainException {
    public TenantNameRequiredException() { super(ErrorCode.VALIDATION_ERROR, "Tenant name is required"); }
}