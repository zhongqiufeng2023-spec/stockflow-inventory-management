package com.elec5619.stockflow.error;

public class ValidationException extends DomainException {
    public ValidationException(String message) { super(ErrorCode.VALIDATION_ERROR, message); }
}