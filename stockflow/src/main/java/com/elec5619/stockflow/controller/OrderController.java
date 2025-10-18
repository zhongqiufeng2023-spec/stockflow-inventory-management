package com.elec5619.stockflow.controller;

import com.elec5619.stockflow.dto.CreateOrderReq;
import com.elec5619.stockflow.dto.OrderResp;
import com.elec5619.stockflow.dto.PagedResult;
import com.elec5619.stockflow.dto.SearchReq;
import com.elec5619.stockflow.error.BadCredentialsException;
import com.elec5619.stockflow.service.OrderService;
import com.elec5619.stockflow.tool.TenantContext;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;

@RestController
@RequiredArgsConstructor
public class OrderController {

    private final OrderService service;

    private Pageable buildPageable(SearchReq req) {
        int page = 0, size = 10;
        if (req != null && req.paginationModel() != null) {
            if (req.paginationModel().page() != null) page = Math.max(0, req.paginationModel().page());
            if (req.paginationModel().pageSize() != null) size = Math.max(1, req.paginationModel().pageSize());
        }

        Sort sort = Sort.unsorted();
        if (req != null && req.sortModel() != null && !req.sortModel().isEmpty()) {
            Sort tmp = Sort.unsorted();
            for (SearchReq.SortItem s : req.sortModel()) {
                if (s == null || s.field() == null) continue;
                String f = mapField(s.field());
                Sort.Direction dir = "desc".equalsIgnoreCase(s.sort()) ? Sort.Direction.DESC : Sort.Direction.ASC;
                tmp = tmp.and(Sort.by(dir, f));
            }
            sort = tmp;
        }
        return PageRequest.of(page, size, sort);
    }

    private String mapField(String uiField) {
        if (uiField == null) return "id";
        String f = uiField.toLowerCase(Locale.ROOT);
        return switch (f) {
            case "created_at" -> "createdAt";
            case "updated_at" -> "updatedAt";
            case "status" -> "status";
            case "address" -> "address";
            case "id" -> "id";
            default -> uiField;
        };
    }

    @PostMapping("/tenants/{tenantId}/orders/search")
    public PagedResult<OrderResp> search(@PathVariable Long tenantId, @RequestBody SearchReq req) {
        String existed = TenantContext.get();
        if (existed == null && tenantId != null) TenantContext.set(String.valueOf(tenantId));
        try {
            Pageable pageable = buildPageable(req);
            return service.search(tenantId, req, pageable);
        } finally {
            if (existed == null) TenantContext.clear();
        }
    }

    @GetMapping("/tenants/{tenantId}/orders/{id}")
    public OrderResp getOne(@PathVariable Long tenantId, @PathVariable Long id) {
        String existed = TenantContext.get();
        if (existed == null && tenantId != null) TenantContext.set(String.valueOf(tenantId));
        try {
            return service.getOne(tenantId, id);
        } finally {
            if (existed == null) TenantContext.clear();
        }
    }

    @PostMapping("/tenants/{tenantId}/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResp create(@PathVariable Long tenantId,
                            @Valid @RequestBody CreateOrderReq req,
                            @AuthenticationPrincipal Long currentUserId) {
        if (currentUserId == null) throw new BadCredentialsException();
        String existed = TenantContext.get();
        if (existed == null && tenantId != null) TenantContext.set(String.valueOf(tenantId));
        try {
            return service.createDraft(req, currentUserId);
        } finally {
            if (existed == null) TenantContext.clear();
        }
    }

    @PutMapping("/tenants/{tenantId}/orders/{id}")
    public OrderResp update(@PathVariable Long tenantId,
                            @PathVariable Long id,
                            @RequestBody CreateOrderReq req,
                            @AuthenticationPrincipal Long currentUserId) {
        if (currentUserId == null) throw new BadCredentialsException();
        String existed = TenantContext.get();
        if (existed == null && tenantId != null) TenantContext.set(String.valueOf(tenantId));
        try {
            return service.update(id, req, currentUserId);
        } finally {
            if (existed == null) TenantContext.clear();
        }
    }

    @DeleteMapping("/tenants/{tenantId}/orders/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long tenantId,
                       @PathVariable Long id,
                       @AuthenticationPrincipal Long currentUserId) {
        if (currentUserId == null) throw new BadCredentialsException();
        String existed = TenantContext.get();
        if (existed == null && tenantId != null) TenantContext.set(String.valueOf(tenantId));
        try {
            service.delete(id, currentUserId);
        } finally {
            if (existed == null) TenantContext.clear();
        }
    }
}
