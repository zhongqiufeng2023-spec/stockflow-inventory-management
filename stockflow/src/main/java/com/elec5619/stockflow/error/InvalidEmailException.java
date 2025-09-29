package com.elec5619.stockflow.error;

public class InvalidEmailException extends DomainException {
    public InvalidEmailException(String email) { super(ErrorCode.VALIDATION_ERROR, "Invalid email: " + email); }
}