package com.elec5619.stockflow.error;

public class ConflictError extends DomainException {
    public ConflictError(String message) { super(ErrorCode.CONFLICT, message); }
}