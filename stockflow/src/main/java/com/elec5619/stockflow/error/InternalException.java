package com.elec5619.stockflow.error;

public class InternalException extends DomainException {
    public InternalException(String message, Throwable cause) { super(ErrorCode.INTERNAL_ERROR, message, cause); }
}
