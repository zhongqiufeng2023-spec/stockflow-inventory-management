package com.elec5619.stockflow.service;

import com.elec5619.stockflow.dto.OrderStatusHistoryResp;
import com.elec5619.stockflow.dto.SearchReq;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderStatusHistoryService {
    Page<OrderStatusHistoryResp> search(Long tenantId, SearchReq req, Pageable pageable);
    OrderStatusHistoryResp getOne(Long tenantId, Long id);
}
