package com.elec5619.stockflow.service;

import com.elec5619.stockflow.dto.AccessDto;
import com.elec5619.stockflow.dto.PagedResult;
import com.elec5619.stockflow.dto.SearchRequest;
import com.elec5619.stockflow.entity.type.Role;

import java.util.List;

public interface AccessService {
    Role getRole(Long userId, Long tenantId);
    List<String> getTenantNames(Long userId);
    PagedResult<AccessDto> search(Long tenantId, SearchRequest req);
    AccessDto createOne(Long tenantId, AccessDto body);
    AccessDto updateOne(Long tenantId, Long userId, AccessDto patch);
    void deleteOne(Long tenantId, Long userId);
}
