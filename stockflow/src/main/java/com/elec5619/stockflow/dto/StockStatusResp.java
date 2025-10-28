package com.elec5619.stockflow.dto;

import java.util.List;
import java.util.Map;

public record StockStatusResp(
        List<StockStatusItem> items,
        Map<String, Integer> statusCounts
) {
    public record StockStatusItem(
            Long id,
            String productName,
            String category,
            Integer stockAmount,

            String status,
            String supplier,
            java.util.List<Integer> dailySales

    ) {}
}
