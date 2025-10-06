package com.elec5619.stockflow.error;

public class EmailRequiredException extends DomainException {
    public EmailRequiredException() { super(ErrorCode.VALIDATION_ERROR, "email is required"); }
}