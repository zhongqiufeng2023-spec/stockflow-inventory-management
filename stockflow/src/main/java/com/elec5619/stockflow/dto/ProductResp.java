package com.elec5619.stockflow.dto;

import java.math.BigDecimal;

public record ProductResp(
        Long id,
        String name,
        String category,
        String supplier,
        BigDecimal price,
        Long version
) {}