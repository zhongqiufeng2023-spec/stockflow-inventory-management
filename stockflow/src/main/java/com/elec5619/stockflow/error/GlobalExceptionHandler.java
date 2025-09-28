package com.elec5619.stockflow.error;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private ProblemDetail problem(HttpStatus status, ErrorCode code, String detail, HttpServletRequest req) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setProperty("code", code.name());
        pd.setProperty("path", req.getRequestURI());
        pd.setProperty("timestamp", OffsetDateTime.now().toString());
        return pd;
    }

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ProblemDetail> handleDomain(DomainException ex, HttpServletRequest req) {
        HttpStatus status = switch (ex.getCode()) {
            case EMAIL_EXISTS, CONFLICT -> HttpStatus.CONFLICT;        // 409
            case BAD_CREDENTIALS        -> HttpStatus.UNAUTHORIZED;    // 401
            case ACCESS_DENIED          -> HttpStatus.FORBIDDEN;       // 403
            case VALIDATION_ERROR       -> HttpStatus.BAD_REQUEST;     // 400
            case NOT_FOUND              -> HttpStatus.NOT_FOUND;       // 404
            case LOCKED                 -> HttpStatus.LOCKED;          // 423
            default                     -> HttpStatus.INTERNAL_SERVER_ERROR; // 500
        };
        return ResponseEntity.status(status)
                .body(problem(status, ex.getCode(), ex.getMessage(), req));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        String detail = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .findFirst().orElse("Validation failed");
        return ResponseEntity.badRequest()
                .body(problem(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_ERROR, detail, req));
    }

    @ExceptionHandler({ AccessDeniedException.class, org.springframework.security.access.AccessDeniedException.class })
    public ResponseEntity<ProblemDetail> handleAccessDenied(Exception ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(problem(HttpStatus.FORBIDDEN, ErrorCode.ACCESS_DENIED, "Access denied", req));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleOther(Exception ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(problem(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.INTERNAL_ERROR, "Internal server error", req));
    }
}
