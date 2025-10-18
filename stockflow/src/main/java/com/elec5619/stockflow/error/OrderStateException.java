package com.elec5619.stockflow.error;

public class OrderStateException extends DomainException {
    public OrderStateException(String message) {
        super(ErrorCode.CONFLICT, message);
    }
}
