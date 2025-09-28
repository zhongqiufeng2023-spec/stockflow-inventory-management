package com.elec5619.stockflow.error;

public class AccessDeniedError extends DomainException {
    public AccessDeniedError(String message) { super(ErrorCode.ACCESS_DENIED, message); }
}