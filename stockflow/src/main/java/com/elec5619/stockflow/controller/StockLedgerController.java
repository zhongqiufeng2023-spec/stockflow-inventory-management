package com.elec5619.stockflow.controller;

import com.elec5619.stockflow.dto.PagedResult;
import com.elec5619.stockflow.dto.SearchReq;
import com.elec5619.stockflow.dto.StockLedgerResp;
import com.elec5619.stockflow.service.StockLedgerService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/tenants/{tenantId}/stock-ledger")
public class StockLedgerController {

    private final StockLedgerService service;

    @PostMapping("/search")
    public PagedResult<StockLedgerResp> search(@PathVariable Long tenantId, @RequestBody SearchReq req) {
        int page = req.paginationModel() == null || req.paginationModel().page() == null ? 0 : req.paginationModel().page();
        int size = req.paginationModel() == null || req.paginationModel().pageSize() == null ? 10 : req.paginationModel().pageSize();

        Sort sort = Sort.unsorted();
        List<SearchReq.SortItem> sm = req.sortModel();
        if (sm != null && !sm.isEmpty()) {
            sort = Sort.by(sm.stream()
                    .map(s -> new Sort.Order(
                            "desc".equalsIgnoreCase(s.sort()) ? Sort.Direction.DESC : Sort.Direction.ASC,
                            s.field()))
                    .toList());
        }
        Pageable pageable = PageRequest.of(page, size, sort);
        return service.search(tenantId, req, pageable);
    }

    @GetMapping("/{id}")
    public StockLedgerResp getOne(@PathVariable Long tenantId, @PathVariable Long id) {
        return service.getOne(tenantId, id);
    }
}
