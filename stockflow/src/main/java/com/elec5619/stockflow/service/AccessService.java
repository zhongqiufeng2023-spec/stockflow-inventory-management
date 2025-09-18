package com.elec5619.stockflow.service;

import com.elec5619.stockflow.dto.AccessReq;
import com.elec5619.stockflow.dto.AccessResp;
import com.elec5619.stockflow.dto.PagedResult;
import com.elec5619.stockflow.dto.SearchReq;
import com.elec5619.stockflow.entity.type.Role;

import java.util.List;

public interface AccessService {
    Role getRole(Long userId, Long tenantId);
    List<String> getTenantNames(Long userId);
    PagedResult<AccessResp> search(Long tenantId, SearchReq req);
    AccessResp createOne(Long tenantId, AccessReq req);
    AccessResp updateOne(Long tenantId, Long userId, AccessResp patch);
    void deleteOne(Long tenantId, Long userId);
}
