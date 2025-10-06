package com.elec5619.stockflow.error;

import lombok.Getter;

@Getter
public abstract class DomainException extends RuntimeException {
    private final ErrorCode code;
    public DomainException(ErrorCode code, String message) { super(message); this.code = code; }
    public DomainException(ErrorCode code, String message, Throwable cause) { super(message, cause); this.code = code; }
}
