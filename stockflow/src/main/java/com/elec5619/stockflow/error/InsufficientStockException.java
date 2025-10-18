package com.elec5619.stockflow.error;

public class InsufficientStockException extends DomainException {
    public InsufficientStockException(Long productId) {
        super(ErrorCode.CONFLICT, "Insufficient stock for product " + productId);
    }
}
