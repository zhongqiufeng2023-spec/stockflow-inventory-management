package com.elec5619.stockflow.dto;

import jakarta.validation.constraints.*;

public record InventoryReq(
        @Positive(message = "productId must be positive")
        Long productId,
        @PositiveOrZero(message = "reorderPoint must be >= 0")
        Integer reorderPoint,
        @PositiveOrZero(message = "safetyLevel must be >= 0")
        Integer safetyLevel,
        @PositiveOrZero(message = "stockAmount must be >= 0")
        Integer stockAmount
) {}
