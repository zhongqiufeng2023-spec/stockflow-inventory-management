package com.elec5619.stockflow.error;

public class BadCredentialsException extends DomainException {
    public BadCredentialsException() { super(ErrorCode.BAD_CREDENTIALS, "Bad credentials"); }
}
