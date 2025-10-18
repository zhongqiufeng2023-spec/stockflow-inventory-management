package com.elec5619.stockflow.controller;

import com.elec5619.stockflow.dto.*;
import com.elec5619.stockflow.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/tenants/{tenantId}/inventories")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    @PreAuthorize("@accessGuard.hasAtLeastRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).MEMBER)")
    public PagedResult<InventoryResp> list(@PathVariable Long tenantId,
                                           @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "20") int pageSize) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(pageSize, 1), 200));
        return inventoryService.list(tenantId, pageable);
    }

    @GetMapping("/{productId}")
    @PreAuthorize("@accessGuard.hasAtLeastRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).MEMBER)")
    public InventoryResp get(@PathVariable Long tenantId, @PathVariable Long productId) {
        return inventoryService.getByProductId(tenantId, productId);
    }

    @PostMapping
    @PreAuthorize("@accessGuard.hasAnyRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).ADMIN, T(com.elec5619.stockflow.entity.type.Role).OWNER)")
    public ResponseEntity<InventoryResp> create(@PathVariable Long tenantId,
                                                @RequestBody @Valid InventoryReq req) {
        InventoryResp created = inventoryService.create(tenantId, req);
        URI location = URI.create("/api/tenants/" + tenantId + "/inventories/" + created.productId());
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{productId}")
    @PreAuthorize("@accessGuard.hasAnyRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).ADMIN, T(com.elec5619.stockflow.entity.type.Role).OWNER)")
    public InventoryResp update(@PathVariable Long tenantId,
                                @PathVariable Long productId,
                                @RequestBody @Valid InventoryReq req) {
        return inventoryService.update(tenantId, productId, req);
    }

    @DeleteMapping("/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("@accessGuard.hasAnyRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).ADMIN, T(com.elec5619.stockflow.entity.type.Role).OWNER)")
    public void delete(@PathVariable Long tenantId, @PathVariable Long productId) {
        inventoryService.delete(tenantId, productId);
    }

    @PostMapping("/adjust")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("@accessGuard.hasAnyRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).ADMIN, T(com.elec5619.stockflow.entity.type.Role).OWNER)")
    public void adjust(@PathVariable Long tenantId,
                       @RequestBody @Valid InventoryAdjustReq req,
                       @AuthenticationPrincipal Long currentUserId) {
        inventoryService.adjust(tenantId, req.productId(), req.quantityDelta(), currentUserId);
    }

    @PostMapping("/search")
    @PreAuthorize("@accessGuard.hasAtLeastRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).MEMBER)")
    public PagedResult<InventoryResp> search(@PathVariable Long tenantId,
                                             @RequestBody SearchReq req) {
        int page = 0, pageSize = 20;
        if (req.paginationModel() != null) {
            if (req.paginationModel().page() != null)     page = Math.max(req.paginationModel().page(), 0);
            if (req.paginationModel().pageSize() != null) pageSize = Math.min(Math.max(req.paginationModel().pageSize(), 1), 200);
        }
        String sortField = "product.id";
        Sort.Direction dir = Sort.Direction.ASC;
        if (req.sortModel() != null && !req.sortModel().isEmpty()) {
            var s = req.sortModel().get(0);
            switch (String.valueOf(s.field())) {
                case "product_id", "productId", "id" -> sortField = "product.id";
                case "reorder_point", "reorderPoint" -> sortField = "reorderPoint";
                case "safety_level", "safetyLevel"   -> sortField = "safetyLevel";
                case "stock_amount", "stockAmount", "onHand" -> sortField = "stockAmount";
                case "created_at", "createdAt"       -> sortField = "createdAt";
                case "updated_at", "updatedAt"       -> sortField = "updatedAt";
                default -> sortField = "product.id";
            }
            dir = "desc".equalsIgnoreCase(String.valueOf(s.sort())) ? Sort.Direction.DESC : Sort.Direction.ASC;
        }
        Pageable pageable = PageRequest.of(page, pageSize, Sort.by(dir, sortField));
        return inventoryService.search(tenantId, req, pageable);
    }

}
