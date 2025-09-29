package com.elec5619.stockflow.error;

public class ConflictException extends DomainException {
    public ConflictException(String message) { super(ErrorCode.CONFLICT, message); }
}