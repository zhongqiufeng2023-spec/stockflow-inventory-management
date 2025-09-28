package com.elec5619.stockflow.error;

public class LockedError extends DomainException {
    public LockedError(String message, Throwable cause) { super(ErrorCode.LOCKED, message, cause); }
}