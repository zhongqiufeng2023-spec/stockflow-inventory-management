package com.elec5619.stockflow.error;

public class CannotGrantOwnerRoleException extends DomainException {
    public CannotGrantOwnerRoleException() { super(ErrorCode.ACCESS_DENIED, "Can not add owner role"); }
}