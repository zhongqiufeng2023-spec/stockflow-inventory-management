package com.elec5619.stockflow.service;

import com.elec5619.stockflow.dto.PagedResult;
import com.elec5619.stockflow.dto.SearchReq;
import com.elec5619.stockflow.dto.StockLedgerResp;
import com.elec5619.stockflow.entity.Inventory;
import org.springframework.data.domain.Pageable;

public interface StockLedgerService {
    PagedResult<StockLedgerResp> search(Long tenantId, SearchReq req, Pageable pageable);
    StockLedgerResp getOne(Long tenantId, Long id);
    void append(Long tenantId, Inventory inv, Integer delta, Long createdById);
}
