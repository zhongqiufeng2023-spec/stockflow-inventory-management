package com.elec5619.stockflow.dto;

import java.time.Instant;

public record InventoryResp(
        Long id,
        Long productId,
        String productName,
        Integer reorderPoint,
        Integer safetyLevel,
        Integer onHand,
        Instant createdAt,
        Instant updatedAt
) {}