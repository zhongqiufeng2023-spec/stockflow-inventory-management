package com.elec5619.stockflow.error;

public class AccessDeniedException extends DomainException {
    public AccessDeniedException(String message) { super(ErrorCode.ACCESS_DENIED, message); }
}