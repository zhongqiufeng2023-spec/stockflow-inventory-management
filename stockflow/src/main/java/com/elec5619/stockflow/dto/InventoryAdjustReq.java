package com.elec5619.stockflow.dto;

import jakarta.validation.constraints.*;

public record InventoryAdjustReq(
        @NotNull @Positive Long productId,
        @NotNull Integer quantityDelta,
        String reason
) {}
