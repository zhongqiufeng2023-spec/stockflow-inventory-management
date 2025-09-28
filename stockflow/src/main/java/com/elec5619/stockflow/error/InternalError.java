package com.elec5619.stockflow.error;

public class InternalError extends DomainException {
    public InternalError(String message, Throwable cause) { super(ErrorCode.INTERNAL_ERROR, message, cause); }
}
