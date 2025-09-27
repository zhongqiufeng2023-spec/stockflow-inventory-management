package com.elec5619.stockflow.error;

import lombok.Getter;

import java.util.Map;

@Getter
public class DomainException extends RuntimeException {
    private final ErrorCode code;
    private final Map<String, Object> context;

    public DomainException(ErrorCode code, String message) {
        super(message);
        this.code = code;
        this.context = null;
    }

    public DomainException(ErrorCode code, String message, Map<String, Object> context) {
        super(message);
        this.code = code;
        this.context = context;
    }

    public DomainException(ErrorCode code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.context = null;
    }

    public DomainException(ErrorCode code, String message, Map<String, Object> context, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.context = context;
    }

    public static DomainException emailExists(String email) {
        return new DomainException(
                ErrorCode.EMAIL_EXISTS,
                "Email already exists: " + email,
                Map.of("email", email)
        );
    }

    public static DomainException notFound(String resource, Object id) {
        return new DomainException(
                ErrorCode.NOT_FOUND,
                resource + " not found: " + id,
                Map.of("resource", resource, "id", id)
        );
    }

    public static DomainException badCredentials() {
        return new DomainException(ErrorCode.BAD_CREDENTIALS, "Bad credentials");
    }

    public static DomainException validation(String msg) {
        return new DomainException(ErrorCode.VALIDATION_ERROR, msg);
    }

    public static DomainException conflict(String msg) {
        return new DomainException(ErrorCode.CONFLICT, msg);
    }

    public static DomainException internal(String msg, Throwable cause) {
        return new DomainException(ErrorCode.INTERNAL_ERROR, msg, cause);
    }

    public static DomainException locked(String msg, Throwable cause) {
        return new DomainException(ErrorCode.LOCKED, msg, cause);
    }
}
