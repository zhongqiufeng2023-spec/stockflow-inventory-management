package com.elec5619.stockflow.error;

public class AccessNotFoundException extends DomainException {
    public AccessNotFoundException(Long tenantId, Long userId) {
        super(ErrorCode.NOT_FOUND, "Access not found: tenant=" + tenantId + ", user=" + userId);
    }
}