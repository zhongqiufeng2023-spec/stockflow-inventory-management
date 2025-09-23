package com.elec5619.stockflow.controller;

import com.elec5619.stockflow.dto.*;
import com.elec5619.stockflow.entity.Tenant;
import com.elec5619.stockflow.service.TenantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
@RestController
@RequestMapping("/api/tenants")
@RequiredArgsConstructor
@Validated
public class TenantController {

    private final TenantService tenantService;

    @GetMapping("/{tenantId}")
    @PreAuthorize("@accessGuard.hasAtLeastRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).MEMBER)")
    public TenantResp get(@PathVariable Long tenantId) {
        return tenantService.get(tenantId);
    }

    @PatchMapping("/{tenantId}")
    @PreAuthorize("@accessGuard.hasExactRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).OWNER)")
    public TenantResp update(@PathVariable Long tenantId,
                             @Valid @RequestBody TenantReq req) {
        return tenantService.update(tenantId, req);
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<TenantResp> create(@AuthenticationPrincipal Long currentUserId,
                                             @Valid @RequestBody TenantReq req) {
        TenantResp created = tenantService.createOne(currentUserId, req);
        URI location = URI.create("/api/tenants/" + created.id());
        return ResponseEntity.created(location).body(created);
    }

    @DeleteMapping("/{tenantId}")
    @PreAuthorize("@accessGuard.hasExactRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).OWNER)")
    public ResponseEntity<Void> deleteTenant(@PathVariable Long tenantId) {
        tenantService.delete(tenantId);
        return ResponseEntity.noContent().build();
    }
}
