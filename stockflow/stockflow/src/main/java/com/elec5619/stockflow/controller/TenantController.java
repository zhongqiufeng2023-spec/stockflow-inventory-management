package com.elec5619.stockflow.controller;

import com.elec5619.stockflow.dto.*;
import com.elec5619.stockflow.entity.type.Role;
import com.elec5619.stockflow.entity.Tenant;
import com.elec5619.stockflow.config.JwtUser;
import com.elec5619.stockflow.service.TenantService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Validated
public class TenantController {

    private final TenantService tenantService;

    @PostMapping("/tenants")
    public ResponseEntity<Tenant> createTenant(@Valid @RequestBody CreateTenantReq req,
                                               @AuthenticationPrincipal JwtUser me) {
        Tenant t = tenantService.createTenant(req.name(), req.description(), me.userId());
        return ResponseEntity.status(HttpStatus.CREATED).body(t);
    }

    @GetMapping("/tenants/{tenantId}")
    public Tenant getTenant(@PathVariable Long tenantId) {
        return tenantService.getTenantById(tenantId);
    }

    @PutMapping("/tenants/{tenantId}")
    public Tenant updateTenant(@PathVariable Long tenantId,
                               @Valid @RequestBody UpdateTenantReq req) {
        return tenantService.updateTenant(tenantId, req.name(), req.description());
    }

    @PostMapping("/tenants/{tenantId}/members")
    public ResponseEntity<Void> addMember(@PathVariable Long tenantId,
                                          @Valid @RequestBody AddMemberReq req) {
        tenantService.addMember(tenantId, req.email(), req.role());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/tenants/{tenantId}/members/role")
    public ResponseEntity<Void> updateMemberRole(@PathVariable Long tenantId,
                                                 @Valid @RequestBody UpdateMemberRoleReq req) {
        tenantService.updateMemberRole(tenantId, req.email(), req.newRole());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/tenants/{tenantId}/members/{userId}")
    public ResponseEntity<Void> removeMember(@PathVariable Long tenantId,
                                             @PathVariable Long userId) {
        tenantService.removeMember(tenantId, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/users/me/tenant-roles")
    public List<TenantRoleResp> myTenantRoles(@AuthenticationPrincipal JwtUser me) {
        return tenantService.listTenantRoles(me.userId());
    }

    @GetMapping("/tenants/{tenantId}/members")
    public List<TenantMemberResp> listMembers(@PathVariable Long tenantId) {
        return tenantService.listMembers(tenantId);
    }

}
