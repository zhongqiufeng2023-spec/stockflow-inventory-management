package com.elec5619.stockflow.error;

public class EmailExistsException extends DomainException {
    public EmailExistsException(String email) { super(ErrorCode.EMAIL_EXISTS, "Email already exists: " + email); }
}
