package com.elec5619.stockflow.service.implemantation;

import com.elec5619.stockflow.dto.PagedResult;
import com.elec5619.stockflow.dto.ProductReq;
import com.elec5619.stockflow.dto.ProductResp;
import com.elec5619.stockflow.dto.SearchReq;
import com.elec5619.stockflow.entity.Product;
import com.elec5619.stockflow.repository.ProductRepository;
import com.elec5619.stockflow.service.ProductService;
import com.elec5619.stockflow.tool.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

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
            TenantContext.clear();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResp get(Long tenantId, Long id) {
        TenantContext.set(tenantId.toString());
        try {
            Product p = productRepo.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
            return toResp(p);
        } finally {
            TenantContext.clear();
        }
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
        } finally {
            TenantContext.clear();
        }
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
            TenantContext.clear();
        }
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
        } finally {
            TenantContext.clear();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<ProductResp> search(Long tenantId, SearchReq req) {
        TenantContext.set(tenantId.toString());
        try {
            int page = Optional.ofNullable(req)
                    .map(SearchReq::paginationModel)
                    .map(SearchReq.PaginationModel::page)
                    .orElse(0);
            int size = Optional.ofNullable(req)
                    .map(SearchReq::paginationModel)
                    .map(SearchReq.PaginationModel::pageSize)
                    .orElse(20);
            size = Math.min(Math.max(size, 1), 200);

            Sort sort = Sort.unsorted();
            List<SearchReq.SortItem> sortItems = Optional.ofNullable(req)
                    .map(SearchReq::sortModel)
                    .orElse(List.of());
            List<Sort.Order> orders = new ArrayList<>();
            for (SearchReq.SortItem s : sortItems) {
                if (s == null || s.field() == null) continue;
                String f = s.field();
                if (!ALLOWED_FIELDS.contains(f)) continue;
                Sort.Direction dir = "desc".equalsIgnoreCase(s.sort())
                        ? Sort.Direction.DESC : Sort.Direction.ASC;
                orders.add(new Sort.Order(dir, f));
            }
            if (!orders.isEmpty()) sort = Sort.by(orders);
            Pageable pageable = PageRequest.of(Math.max(page, 0), size, sort);

            List<Specification<Product>> conditions = new ArrayList<>();

            SearchReq.FilterModel fm = (req == null) ? null : req.filterModel();
            if (fm != null && fm.items() != null) {
                for (SearchReq.FilterItem it : fm.items()) {
                    if (it == null || it.field() == null || it.operator() == null) continue;
                    final String field = it.field();
                    if (!ALLOWED_FIELDS.contains(field)) continue;
                    final String op = it.operator().toLowerCase();
                    final Object val = it.value();

                    Specification<Product> sp = switch (op) {
                        case "eq" -> (root, query, cb) ->
                                cb.equal(root.get(field), cast(field, val));

                        case "like" -> (root, query, cb) ->
                                STRING_FIELDS.contains(field)
                                        ? cb.like(cb.lower(root.get(field).as(String.class)),
                                        "%" + String.valueOf(val).toLowerCase() + "%")
                                        : cb.conjunction();

                        case "gt" -> (root, query, cb) -> {
                            if ("price".equals(field)) {
                                var v = (java.math.BigDecimal) cast(field, val);
                                return cb.greaterThan(root.get("price"), v);
                            } else if ("id".equals(field) || "version".equals(field)) {
                                var v = (Long) cast(field, val);
                                return cb.greaterThan(root.get(field), v);
                            }
                            return cb.conjunction();
                        };

                        case "gte" -> (root, query, cb) -> {
                            if ("price".equals(field)) {
                                var v = (java.math.BigDecimal) cast(field, val);
                                return cb.greaterThanOrEqualTo(root.get("price"), v);
                            } else if ("id".equals(field) || "version".equals(field)) {
                                var v = (Long) cast(field, val);
                                return cb.greaterThanOrEqualTo(root.get(field), v);
                            }
                            return cb.conjunction();
                        };

                        case "lt" -> (root, query, cb) -> {
                            if ("price".equals(field)) {
                                var v = (java.math.BigDecimal) cast(field, val);
                                return cb.lessThan(root.get("price"), v);
                            } else if ("id".equals(field) || "version".equals(field)) {
                                var v = (Long) cast(field, val);
                                return cb.lessThan(root.get(field), v);
                            }
                            return cb.conjunction();
                        };

                        case "lte" -> (root, query, cb) -> {
                            if ("price".equals(field)) {
                                var v = (java.math.BigDecimal) cast(field, val);
                                return cb.lessThanOrEqualTo(root.get("price"), v);
                            } else if ("id".equals(field) || "version".equals(field)) {
                                var v = (Long) cast(field, val);
                                return cb.lessThanOrEqualTo(root.get(field), v);
                            }
                            return cb.conjunction();
                        };

                        case "in" -> (root, query, cb) -> {
                            List<?> list = (val instanceof List<?> l) ? l : List.of(val);
                            return root.get(field).in(list.stream().map(v -> cast(field, v)).toList());
                        };

                        default -> (root, query, cb) -> cb.conjunction();
                    };

                    conditions.add(sp);
                }
            }

            if (fm != null && fm.quickFilterValues() != null && !fm.quickFilterValues().isEmpty()) {
                conditions.add((root, query, cb) -> {
                    var disj = cb.disjunction();
                    for (String kw : fm.quickFilterValues()) {
                        if (kw == null || kw.isBlank()) continue;
                        String k = "%" + kw.toLowerCase() + "%";
                        disj.getExpressions().add(cb.like(cb.lower(root.get("name").as(String.class)), k));
                        disj.getExpressions().add(cb.like(cb.lower(root.get("category").as(String.class)), k));
                        disj.getExpressions().add(cb.like(cb.lower(root.get("supplier").as(String.class)), k));
                    }
                    return disj.getExpressions().isEmpty() ? cb.conjunction() : disj;
                });
            }

            Specification<Product> spec = conditions.isEmpty()
                    ? ((root, q, cb) -> cb.conjunction())
                    : Specification.allOf(conditions);

            Page<Product> p = productRepo.findAll(spec, pageable);
            return new PagedResult<>(p.map(ProductServiceImpl::toResp).toList(), p.getTotalElements());
        } finally {
            TenantContext.clear();
        }
    }

    private static final Set<String> ALLOWED_FIELDS =
            Set.of("id", "name", "category", "supplier", "price", "version");

    private static final Set<String> STRING_FIELDS =
            Set.of("name", "category", "supplier");

    private static Object cast(String field, Object v) {
        if (v == null) return null;
        return switch (field) {
            case "price" -> (v instanceof java.math.BigDecimal bd)
                    ? bd : new java.math.BigDecimal(v.toString());
            case "id", "version" -> (v instanceof Number n)
                    ? n.longValue() : Long.parseLong(v.toString());
            default -> v.toString();
        };
    }
}
