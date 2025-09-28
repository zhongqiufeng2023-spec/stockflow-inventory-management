package com.elec5619.stockflow.error;

public class NotFoundError extends DomainException {
    public NotFoundError(String resource, Object id) { super(ErrorCode.NOT_FOUND, resource + " not found: " + id); }
}