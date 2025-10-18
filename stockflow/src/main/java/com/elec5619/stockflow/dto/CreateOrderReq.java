package com.elec5619.stockflow.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record CreateOrderReq(
        String status,
        @NotBlank String address,
        @NotNull @Size(min = 1) List<Item> items
) {
    public record Item(
            @NotNull
            @JsonProperty("productId")
            @JsonAlias({"product_id", "pid"})
            Long productId,

            @NotNull @Min(1)
            @JsonProperty("quantity")
            @JsonAlias({"qty"})
            Integer quantity,

            @JsonProperty("unitPrice")
            @JsonAlias({"unit_price", "price"})
            BigDecimal unitPrice
    ) { }
}
