package com.elec5619.stockflow.controller;

import com.elec5619.stockflow.dto.*;
import com.elec5619.stockflow.entity.type.Role;
import com.elec5619.stockflow.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.net.URI;

@RestController
@RequiredArgsConstructor
@RequestMapping("/tenants/{tenantId}/products")
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @PreAuthorize("@accessGuard.hasAtLeastRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).ADMIN)")
    public ResponseEntity<ProductResp> create(@PathVariable Long tenantId, @Valid @RequestBody ProductReq req) {
        ProductResp resp = productService.create(tenantId, req);
        return ResponseEntity.created(URI.create("/api/tenants/" + tenantId + "/products/" + resp.id())).body(resp);
    }

    @GetMapping("/{id}")
    @PreAuthorize("@accessGuard.hasAtLeastRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).MEMBER)")
    public ProductResp get(@PathVariable Long tenantId, @PathVariable Long id) {
        return productService.get(tenantId, id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@accessGuard.hasAtLeastRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).ADMIN)")
    public ProductResp update(@PathVariable Long tenantId,
                              @PathVariable Long id,
                              @RequestParam(required = false) Long version,
                              @Valid @RequestBody ProductReq req) {
        return productService.update(tenantId, id, req, version);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@accessGuard.hasAtLeastRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).ADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long tenantId, @PathVariable Long id) {
        productService.delete(tenantId, id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @PreAuthorize("@accessGuard.hasAtLeastRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).MEMBER)")
    public PagedResult<ProductResp> list(@PathVariable Long tenantId,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "20") int pageSize) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(pageSize,1), 200));
        return productService.list(tenantId, keyword, pageable);
    }

    @PostMapping("/search")
    @PreAuthorize("@accessGuard.hasAtLeastRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).MEMBER)")
    public PagedResult<ProductResp> search(@PathVariable Long tenantId,
                                           @RequestBody @Valid SearchReq req) {
        return productService.search(tenantId, req);
    }
}