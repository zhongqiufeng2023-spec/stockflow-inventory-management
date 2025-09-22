package com.elec5619.stockflow.controller;

import com.elec5619.stockflow.dto.*;
import com.elec5619.stockflow.service.AccessService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Validated
public class AccessController {
    private final AccessService accessService;

    @GetMapping("/tenants")
    @PreAuthorize("isAuthenticated()")
    public List<TenantShortResp> listTenants(@AuthenticationPrincipal Long currentUserId) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        Long userId = (Long) auth.getPrincipal();
        return accessService.listMyTenants(userId);
    }

    @PostMapping("/tenants/{tenantId}/access/search")
    @PreAuthorize("@accessGuard.hasAtLeastRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).MEMBER)")
    public PagedResult<AccessResp> search(@PathVariable Long tenantId,
                                          @Valid @RequestBody SearchReq req) {
        return accessService.search(tenantId, req);
    }

    @PostMapping("/tenants/{tenantId}/access")
    @PreAuthorize("@accessGuard.hasExactRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).OWNER)")
    public ResponseEntity<AccessResp> create(@PathVariable Long tenantId,
                                             @Valid @RequestBody AccessReq req) {
        AccessResp created = accessService.createOne(tenantId, req);
        URI location = URI.create(String.format("/api/tenants/%d/access/%d", tenantId, created.id()));
        return ResponseEntity.created(location).body(created);
    }

    @PatchMapping("/tenants/{tenantId}/access/{userId}")
    @PreAuthorize("@accessGuard.hasExactRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).OWNER)")
    public AccessResp update(@PathVariable Long tenantId,
                             @PathVariable Long userId,
                             @Valid @RequestBody AccessResp patch) {
        return accessService.updateOne(tenantId, userId, patch);
    }

    @DeleteMapping("/tenants/{tenantId}/access/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("@accessGuard.hasExactRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).OWNER)")
    public void delete(@PathVariable Long tenantId,
                       @PathVariable Long userId) {
        accessService.deleteOne(tenantId, userId);
    }

}
