package com.elec5619.stockflow.service.implemantation;

import com.elec5619.stockflow.dto.*;
import com.elec5619.stockflow.entity.Product;
import com.elec5619.stockflow.repository.ProductRepository;
import com.elec5619.stockflow.service.ProductService;
import com.elec5619.stockflow.tool.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepo;

    private static ProductResp toResp(Product p) {
        return new ProductResp(p.getId(), p.getName(), p.getCategory(),
                p.getSupplier(), p.getPrice(), p.getVersion());
    }

    @Override
    @Transactional
    public ProductResp create(Long tenantId, ProductReq req) {
        TenantContext.set(tenantId.toString());
        try {
            Product p = new Product();
            p.setName(req.name().trim());
            p.setCategory(req.category().trim());
            p.setSupplier(req.supplier().trim());
            p.setPrice(req.price());
            p = productRepo.save(p);
            return toResp(p);
        } finally {
            TenantContext.clear(); }
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResp get(Long tenantId, Long id) {
        TenantContext.set(tenantId.toString());
        try {
            Product p = productRepo.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
            return toResp(p);
        } finally { TenantContext.clear(); }
    }

    @Override
    @Transactional
    public ProductResp update(Long tenantId, Long id, ProductReq req, Long version) {
        TenantContext.set(tenantId.toString());
        try {
            Product p = productRepo.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

            if (version != null && !version.equals(p.getVersion())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Version conflict");
            }
            p.setName(req.name().trim());
            p.setCategory(req.category().trim());
            p.setSupplier(req.supplier().trim());
            p.setPrice(req.price());
            return toResp(productRepo.save(p));
        } finally { TenantContext.clear(); }
    }

    @Override
    @Transactional
    public void delete(Long tenantId, Long id) {
        TenantContext.set(tenantId.toString());
        try {
            Product p = productRepo.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
            try {
                productRepo.delete(p);
            } catch (DataIntegrityViolationException ex) {

                throw new ResponseStatusException(HttpStatus.CONFLICT, "Product is referenced by other records");
            }
        } finally {
            TenantContext.clear(); }
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<ProductResp> list(Long tenantId, String keyword, Pageable pageable) {
        TenantContext.set(tenantId.toString());
        try {
            String kw = keyword == null ? "" : keyword.trim();
            Page<Product> page = kw.isEmpty()
                    ? productRepo.findAll(pageable)
                    : productRepo.findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCase(kw, kw, pageable);
            return new PagedResult<>(page.map(ProductServiceImpl::toResp).toList(), page.getTotalElements());
        } finally { TenantContext.clear(); }
    }
}