package com.elec5619.stockflow.error;

public class UserNotFoundException extends DomainException {
    public UserNotFoundException(Object key) {
        super(ErrorCode.NOT_FOUND, "User not found: " + key);
    }
}