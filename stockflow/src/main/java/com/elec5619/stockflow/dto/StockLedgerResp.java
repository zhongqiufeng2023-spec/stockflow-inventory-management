package com.elec5619.stockflow.dto;

import java.time.Instant;

public record StockLedgerResp(
        Long id,
        Long productId,
        String productName,
        Long refOrderId,
        Long operatorId,
        String operatorName,
        Instant createdAt,
        Integer quantityDelta
) {}
