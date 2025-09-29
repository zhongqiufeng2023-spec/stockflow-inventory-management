package com.elec5619.stockflow.error;

public class TenantDescriptionTooLongException extends DomainException {
    public TenantDescriptionTooLongException(int max) {
        super(ErrorCode.VALIDATION_ERROR, "Description is too long (max " + max + ")");
    }
}