package com.elec5619.stockflow.error;

public class ValidationError extends DomainException {
    public ValidationError(String message) { super(ErrorCode.VALIDATION_ERROR, message); }
}