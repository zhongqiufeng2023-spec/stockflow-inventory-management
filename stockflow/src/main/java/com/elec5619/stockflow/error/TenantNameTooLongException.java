package com.elec5619.stockflow.error;

public class TenantNameTooLongException extends DomainException {
    public TenantNameTooLongException(int max) {
        super(ErrorCode.VALIDATION_ERROR, "Tenant name is too long (max " + max + ")");
    }
}