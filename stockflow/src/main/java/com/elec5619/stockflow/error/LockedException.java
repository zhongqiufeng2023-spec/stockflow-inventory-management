package com.elec5619.stockflow.error;

public class LockedException extends DomainException {
    public LockedException(String message, Throwable cause) { super(ErrorCode.LOCKED, message, cause); }
}