package com.elec5619.stockflow.controller;

import com.elec5619.stockflow.dto.OrderStatusHistoryResp;
import com.elec5619.stockflow.dto.SearchReq;
import com.elec5619.stockflow.service.OrderStatusHistoryService;
import com.elec5619.stockflow.tool.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;

@RestController
@RequiredArgsConstructor
public class OrderStatusHistoryController {

    private final OrderStatusHistoryService service;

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
        } else {
            sort = Sort.by(Sort.Direction.DESC, "createdAt");
        }
        return PageRequest.of(page, size, sort);
    }

    private String mapField(String uiField) {
        if (uiField == null) return "createdAt";
        return switch (uiField.toLowerCase(Locale.ROOT)) {
            case "id" -> "id";
            case "ref_order_id", "order_id" -> "order.id";
            case "to_status" -> "toStatus";
            case "created_at" -> "createdAt";
            case "created_by_id" -> "user.id";
            case "created_by_name" -> "user.name";
            default -> uiField;
        };
    }

    @PostMapping("/tenants/{tenantId}/order-status-history/search")
    public Page<OrderStatusHistoryResp> search(
            @PathVariable Long tenantId,
            @RequestBody SearchReq req
    ) {
        String existed = TenantContext.get();
        if (existed == null && tenantId != null) TenantContext.set(String.valueOf(tenantId));
        try {
            Pageable pageable = buildPageable(req);
            return service.search(tenantId, req, pageable);
        } finally {
            if (existed == null) TenantContext.clear();
        }
    }

    @GetMapping("/tenants/{tenantId}/order-status-history/{id}")
    public OrderStatusHistoryResp getOne(
            @PathVariable Long tenantId,
            @PathVariable Long id
    ) {
        return service.getOne(tenantId, id);
    }
}
