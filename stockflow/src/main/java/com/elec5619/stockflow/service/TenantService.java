package com.elec5619.stockflow.service;

import com.elec5619.stockflow.dto.TenantReq;
import com.elec5619.stockflow.dto.TenantResp;

public interface TenantService {
    TenantResp get(Long tenantId);
    TenantResp update(Long tenantId, TenantReq req);
    TenantResp createOne(Long userId, TenantReq req);
    void delete(Long tenantId);
}


