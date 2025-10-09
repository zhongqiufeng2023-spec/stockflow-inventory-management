package com.elec5619.stockflow.controller;

import com.elec5619.stockflow.dto.DateReq;
import com.elec5619.stockflow.service.DashboardService;
import com.elec5619.stockflow.dto.OrderSeriesResp;
import com.elec5619.stockflow.dto.OrderValueSeriesResp;
import com.elec5619.stockflow.dto.StockStatusResp;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tenants/{tenantId}/dashboard")
@Validated
@RequiredArgsConstructor
@Slf4j
public class DashboardController {
    private final DashboardService dashboardService;
    @PostMapping("/date")
    @PreAuthorize("@accessGuard.hasAtLeastRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).MEMBER)")
    public ResponseEntity<Void> updateDashboardDate(@PathVariable Long tenantId, @Valid @RequestBody DateReq req) {
        dashboardService.buildMonthWindow(req);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/orders-series")
    @PreAuthorize("@accessGuard.hasAtLeastRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).MEMBER)")
    public ResponseEntity<OrderSeriesResp> getOrdersSeries(@PathVariable Long tenantId, @Valid @RequestBody DateReq req) {
        OrderSeriesResp resp = dashboardService.getMonthlyOrdersSeries(req);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/order-values")
    @PreAuthorize("@accessGuard.hasAtLeastRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).MEMBER)")
    public ResponseEntity<OrderValueSeriesResp> getOrderValues(@PathVariable Long tenantId, @Valid @RequestBody DateReq req) {
        OrderValueSeriesResp resp = dashboardService.getOrderValueSeries(req);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/stock-status")
    @PreAuthorize("@accessGuard.hasAtLeastRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).MEMBER)")
    public ResponseEntity<StockStatusResp> getStockStatus(@PathVariable Long tenantId) {
        StockStatusResp resp = dashboardService.getStockStatus();
        return ResponseEntity.ok(resp);
    }
}
