package com.elec5619.stockflow.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductReq(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Size(max = 255) String category,
        @NotBlank @Size(max = 255) String supplier,
        @NotNull @PositiveOrZero BigDecimal price
) {}