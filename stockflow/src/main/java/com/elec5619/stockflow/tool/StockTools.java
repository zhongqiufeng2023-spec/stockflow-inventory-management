package com.elec5619.stockflow.tool;


import com.elec5619.stockflow.dto.*;
import com.elec5619.stockflow.service.InventoryService;
import com.elec5619.stockflow.service.OrderService;
import com.elec5619.stockflow.service.ProductService;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;


@Component("stockTools")
@RequiredArgsConstructor
public class StockTools {
    private final ProductService productService;
    private final InventoryService inventoryService;
    private final OrderService orderService;

    @Tool("Return the current system time in UTC as an ISO-8601 formatted string.")
    public String getCurrentTime() {
        return Instant.now().toString();
    }

    @Tool("Return all products of current tenant")
    public List<ProductResp> listAllProducts(Long tenantId)
    {
        return productService.listAll(tenantId);
    }

    @Tool("Return all inventory of current tenant")
    public List<InventoryResp> listAllInventory(Long tenantId)
    {
        return inventoryService.listAll(tenantId);
    }

    @Tool("Return all orders of current tenant")
    public List<OrderResp> listAllOrders(Long tenantId) {
        return orderService.listAll(tenantId);
    }

    @Tool("Get product details")
    public ProductResp get(Long tenantId, Long productId){
        return productService.get(tenantId, productId);
    }

    @Tool("Return the best-selling product within a given time range (or all-time if no range provided)")
    public ProductSalesResp getBestSellingProduct(Long tenantId, Instant startTime, Instant endTime) {
        List<OrderResp> orders = orderService.listAll(tenantId);

        Stream<OrderResp> filtered = orders.stream();
        if (startTime != null && endTime != null) {
            filtered = filtered.filter(o ->
                    !o.createdAt().isBefore(startTime) && !o.createdAt().isAfter(endTime)
            );
        }

        Map<Long, Long> productSales = filtered
                .flatMap(o -> o.items().stream())
                .collect(Collectors.groupingBy(
                        OrderResp.Item::productId,
                        Collectors.summingLong(OrderResp.Item::quantity)
                ));

        return productSales.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(entry -> {
                    Long productId = entry.getKey();
                    Long totalQuantity = entry.getValue();
                    String productName = orders.stream()
                            .flatMap(o -> o.items().stream())
                            .filter(i -> i.productId().equals(productId))
                            .map(OrderResp.Item::productName)
                            .findFirst()
                            .orElse("Unknown Product");
                    return new ProductSalesResp(productId, productName, totalQuantity);
                })
                .orElse(null);
    }

    @Tool("Return the top-selling product by total revenue within a given time range (or all-time if no range provided)")
    public ProductRevenueResp getBestRevenueProduct(Long tenantId, Instant startTime, Instant endTime) {
        List<OrderResp> orders = orderService.listAll(tenantId);

        Stream<OrderResp> filtered = orders.stream();
        if (startTime != null && endTime != null) {
            filtered = filtered.filter(o ->
                    !o.createdAt().isBefore(startTime) && !o.createdAt().isAfter(endTime)
            );
        }

        Map<Long, BigDecimal> productRevenue = filtered
                .flatMap(o -> o.items().stream())
                .collect(Collectors.groupingBy(
                        OrderResp.Item::productId,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                i -> i.unitPrice().multiply(BigDecimal.valueOf(i.quantity())),
                                BigDecimal::add
                        )
                ));

        return productRevenue.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(entry -> {
                    Long productId = entry.getKey();
                    BigDecimal totalRevenue = entry.getValue();
                    String productName = orders.stream()
                            .flatMap(o -> o.items().stream())
                            .filter(i -> i.productId().equals(productId))
                            .map(OrderResp.Item::productName)
                            .findFirst()
                            .orElse("Unknown Product");
                    return new ProductRevenueResp(productId, productName, totalRevenue);
                })
                .orElse(null);
    }
}
