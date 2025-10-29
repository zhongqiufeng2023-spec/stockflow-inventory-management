package com.elec5619.stockflow.service;

import com.elec5619.stockflow.dto.PagedResult;
import com.elec5619.stockflow.dto.ProductReq;
import com.elec5619.stockflow.dto.ProductResp;
import com.elec5619.stockflow.dto.SearchReq;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductService {
    ProductResp create(Long tenantId, ProductReq req);
    ProductResp get(Long tenantId, Long id);
    ProductResp update(Long tenantId, Long id, ProductReq req, Long version);
    void delete(Long tenantId, Long id);
    PagedResult<ProductResp> list(Long tenantId, String keyword, Pageable pageable);
    PagedResult<ProductResp> search(Long tenantId, SearchReq req);
    List<ProductResp> listAll(Long tenantId);
}