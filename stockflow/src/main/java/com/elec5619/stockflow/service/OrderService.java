package com.elec5619.stockflow.service;

import com.elec5619.stockflow.dto.CreateOrderReq;
import com.elec5619.stockflow.dto.OrderResp;
import com.elec5619.stockflow.dto.PagedResult;
import com.elec5619.stockflow.dto.SearchReq;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface OrderService {
    OrderResp createDraft(CreateOrderReq req, Long userId);
    OrderResp submit(Long orderId, Long userId);
    OrderResp complete(Long orderId, Long userId);
    OrderResp cancel(Long orderId, Long userId);

    PagedResult<OrderResp> search(Long tenantId, SearchReq req, Pageable pageable);
    OrderResp getOne(Long tenantId, Long id);
    OrderResp update(Long orderId, CreateOrderReq req, Long userId);
    void delete(Long orderId, Long userId);
    List<OrderResp> listAll(Long tenantId);
}
