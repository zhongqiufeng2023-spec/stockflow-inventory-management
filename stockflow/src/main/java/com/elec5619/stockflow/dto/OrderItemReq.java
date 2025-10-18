package com.elec5619.stockflow.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record OrderItemReq(
        @NotNull Long productId,
        @NotNull Integer quantity,
        @NotNull BigDecimal unitPrice
) {}