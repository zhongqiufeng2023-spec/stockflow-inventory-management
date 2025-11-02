package com.elec5619.stockflow.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record ProductSalesResp(
        Long productId,
        String productName,
        Long totalQuantity
) {}
