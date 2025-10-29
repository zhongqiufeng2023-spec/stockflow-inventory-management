package com.elec5619.stockflow.service;

import com.elec5619.stockflow.dto.InventoryReq;
import com.elec5619.stockflow.dto.InventoryResp;
import com.elec5619.stockflow.dto.PagedResult;
import com.elec5619.stockflow.dto.SearchReq;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface InventoryService {
    InventoryResp create(Long tenantId, InventoryReq req);
    InventoryResp getByProductId(Long tenantId, Long productId);
    InventoryResp update(Long tenantId, Long productId, InventoryReq req);
    void delete(Long tenantId, Long productId);
    PagedResult<InventoryResp> list(Long tenantId, Pageable pageable);
    PagedResult<InventoryResp> search(Long tenantId, SearchReq req, Pageable pageable);
    void adjust(Long tenantId, Long productId, int quantityDelta, Long currentUserId);
    List<InventoryResp> listAll(Long tenantId);
}



