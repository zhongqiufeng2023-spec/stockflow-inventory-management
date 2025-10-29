package com.elec5619.stockflow.tool;


import com.elec5619.stockflow.dto.InventoryResp;
import com.elec5619.stockflow.dto.OrderResp;
import com.elec5619.stockflow.dto.ProductResp;
import com.elec5619.stockflow.service.InventoryService;
import com.elec5619.stockflow.service.OrderService;
import com.elec5619.stockflow.service.ProductService;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;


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

}
