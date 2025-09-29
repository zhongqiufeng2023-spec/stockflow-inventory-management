package com.elec5619.stockflow.error;

public class OwnerRoleImmutableException extends DomainException {
    public OwnerRoleImmutableException() { super(ErrorCode.ACCESS_DENIED, "Owner role cannot be modified"); }
}