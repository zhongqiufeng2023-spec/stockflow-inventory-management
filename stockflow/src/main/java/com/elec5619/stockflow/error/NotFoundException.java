package com.elec5619.stockflow.error;

public class NotFoundException extends DomainException {
    public NotFoundException(String resource, Object id) { super(ErrorCode.NOT_FOUND, resource + " not found: " + id); }
}