package com.elec5619.stockflow.service.implemantation;

import com.elec5619.stockflow.dto.InventoryReq;
import com.elec5619.stockflow.dto.InventoryResp;
import com.elec5619.stockflow.dto.PagedResult;
import com.elec5619.stockflow.dto.SearchReq;
import com.elec5619.stockflow.entity.Inventory;
import com.elec5619.stockflow.entity.OrderItem;
import com.elec5619.stockflow.entity.Product;
import com.elec5619.stockflow.entity.StockLedger;
import com.elec5619.stockflow.entity.User;
import com.elec5619.stockflow.error.BadCredentialsException;
import com.elec5619.stockflow.error.ConflictException;
import com.elec5619.stockflow.error.ResourceNotFoundException;
import com.elec5619.stockflow.error.ValidationException;
import com.elec5619.stockflow.repository.InventoryRepository;
import com.elec5619.stockflow.repository.ProductRepository;
import com.elec5619.stockflow.repository.StockLedgerRepository;
import com.elec5619.stockflow.service.InventoryService;
import com.elec5619.stockflow.tool.TenantContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepo;
    private final ProductRepository productRepo;
    private final StockLedgerRepository ledgerRepo;

    @PersistenceContext
    private EntityManager em;

    private static InventoryResp toResp(Inventory inv) {
        int onHand = inv.getStockAmount() == null ? 0 : inv.getStockAmount();
        return new InventoryResp(
                inv.getProduct().getId(),
                inv.getProduct().getId(),
                inv.getProduct().getName(),
                inv.getReorderPoint(),
                inv.getSafetyLevel(),
                onHand,
                inv.getCreatedAt(),
                inv.getUpdatedAt()
        );
    }

    @Override
    @Transactional
    public InventoryResp create(Long tenantId, InventoryReq req) {
        TenantContext.set(tenantId.toString());
        try {
            if (req.productId() == null || req.productId() <= 0) {
                throw new ValidationException("productId is required");
            }
            Long productId = req.productId();

            Product product = productRepo.findById(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Product", productId));

            if (inventoryRepo.existsByProduct_Id(productId)) {
                throw new ConflictException("Inventory already exists for product " + productId);
            }

            Inventory inv = new Inventory();
            inv.setProduct(product);
            inv.setReorderPoint(req.reorderPoint() == null ? 0 : req.reorderPoint());
            inv.setSafetyLevel(req.safetyLevel() == null ? 0 : req.safetyLevel());
            inv.setStockAmount(req.stockAmount() == null ? 0 : req.stockAmount());

            return toResp(inventoryRepo.save(inv));
        } finally {
            TenantContext.clear();
        }
    }

    @Override
    public InventoryResp getByProductId(Long tenantId, Long productId) {
        TenantContext.set(tenantId.toString());
        try {
            Inventory inv = inventoryRepo.findByProductId(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Inventory for product " + productId));
            return toResp(inv);
        } finally {
            TenantContext.clear();
        }
    }

    @Override
    @Transactional
    public InventoryResp update(Long tenantId, Long productId, InventoryReq req) {
        TenantContext.set(tenantId.toString());
        try {
            Inventory inv = inventoryRepo.findByProductId(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Inventory for product " + productId));

            Integer before = inv.getStockAmount() == null ? 0 : inv.getStockAmount();

            if (req.reorderPoint() != null) inv.setReorderPoint(req.reorderPoint());
            if (req.safetyLevel()  != null) inv.setSafetyLevel(req.safetyLevel());
            if (req.stockAmount()  != null) inv.setStockAmount(req.stockAmount());

            inventoryRepo.saveAndFlush(inv);

            Integer after = inv.getStockAmount() == null ? 0 : inv.getStockAmount();
            int delta = after - before;
            if (delta != 0) {
                Long uid = currentUserIdOrNull();
                if (uid == null) throw new BadCredentialsException();
                appendLedger(inv, delta, uid, null);
            }

            return toResp(inv);
        } finally {
            TenantContext.clear();
        }
    }

    @Override
    @Transactional
    public void delete(Long tenantId, Long productId) {
        TenantContext.set(tenantId.toString());
        try {
            if (inventoryRepo.findByProductId(productId).isEmpty()) {
                throw new ResourceNotFoundException("Inventory for product " + productId);
            }
            inventoryRepo.deleteByProduct_Id(productId);
        } finally {
            TenantContext.clear();
        }
    }

    @Override
    public PagedResult<InventoryResp> list(Long tenantId, Pageable pageable) {
        TenantContext.set(tenantId.toString());
        try {
            Page<Inventory> page = inventoryRepo.findAll(pageable);
            return new PagedResult<>(
                    page.map(InventoryServiceImpl::toResp).toList(),
                    page.getTotalElements()
            );
        } finally {
            TenantContext.clear();
        }
    }

    @Override
    public PagedResult<InventoryResp> search(Long tenantId, SearchReq req, Pageable pageable) {
        TenantContext.set(tenantId.toString());
        try {
            Specification<Inventory> spec = buildSpec(req);
            Page<Inventory> page = inventoryRepo.findAll(spec, pageable);
            return new PagedResult<>(
                    page.map(InventoryServiceImpl::toResp).toList(),
                    page.getTotalElements()
            );
        } finally {
            TenantContext.clear();
        }
    }

    private Specification<Inventory> buildSpec(SearchReq req) {
        return (root, query, cb) -> {
            List<Predicate> ands = new ArrayList<>();

            if (req != null && req.filterModel() != null && req.filterModel().items() != null) {
                for (var f : req.filterModel().items()) {
                    String field = String.valueOf(f.field());
                    String op    = String.valueOf(f.operator()).toLowerCase();
                    Object val   = f.value();

                    boolean isEmptyOp = "isempty".equals(op) || "isnotempty".equals(op);
                    if (!isEmptyOp && (val == null || "".equals(val))) continue;

                    Path<?> path = switch (field) {
                        case "id", "productId", "product_id" -> root.get("product").get("id");
                        case "productName", "product_name"    -> root.get("product").get("name");
                        case "reorderPoint", "reorder_point"  -> root.get("reorderPoint");
                        case "safetyLevel", "safety_level"    -> root.get("safetyLevel");
                        case "stockAmount", "stock_amount", "onHand" -> root.get("stockAmount");
                        case "createdAt", "created_at"        -> root.get("createdAt");
                        case "updatedAt", "updated_at"        -> root.get("updatedAt");
                        default -> null;
                    };
                    if (path == null) continue;

                    Predicate p = null;
                    switch (op) {
                        case "eq"  -> p = cb.equal(path, cast(path, val));
                        case "ne"  -> p = cb.notEqual(path, cast(path, val));
                        case "gt"  -> p = cb.greaterThan(asComparable(path), (Comparable) cast(path, val));
                        case "lt"  -> p = cb.lessThan(asComparable(path), (Comparable) cast(path, val));
                        case "gte" -> p = cb.greaterThanOrEqualTo(asComparable(path), (Comparable) cast(path, val));
                        case "lte" -> p = cb.lessThanOrEqualTo(asComparable(path), (Comparable) cast(path, val));
                        case "in"  -> {
                            @SuppressWarnings("unchecked")
                            Expression<Object> expr = (Expression<Object>) path;
                            var in = cb.in(expr);
                            if (val instanceof Iterable<?> it) {
                                for (Object v : it) in.value(cast(path, v));
                            } else {
                                for (String v : String.valueOf(val).split(",")) {
                                    in.value(cast(path, v.trim()));
                                }
                            }
                            p = in;
                        }
                        case "like" -> {
                            String s = String.valueOf(val);
                            if (!s.startsWith("%")) s = "%" + s;
                            if (!s.endsWith("%"))   s = s + "%";
                            p = cb.like(path.as(String.class), s);
                        }
                        case "isempty" -> {
                            if (path.getJavaType() == String.class) p = cb.or(cb.isNull(path), cb.equal(path.as(String.class), ""));
                            else p = cb.isNull(path);
                        }
                        case "isnotempty" -> {
                            if (path.getJavaType() == String.class) p = cb.and(cb.isNotNull(path), cb.notEqual(path.as(String.class), ""));
                            else p = cb.isNotNull(path);
                        }
                    }
                    if (p != null) ands.add(p);
                }
            }

            if (req != null && req.filterModel() != null && req.filterModel().quickFilterValues() != null) {
                for (String token : req.filterModel().quickFilterValues()) {
                    if (token == null || token.isBlank()) continue;
                    List<Predicate> ors = new ArrayList<>();
                    ors.add(cb.like(root.get("product").get("name"), "%" + token + "%"));
                    if (token.chars().allMatch(Character::isDigit)) {
                        ors.add(cb.equal(root.get("product").get("id"), Long.parseLong(token)));
                    }
                    ands.add(cb.or(ors.toArray(Predicate[]::new)));
                }
            }

            return ands.isEmpty() ? cb.conjunction() : cb.and(ands.toArray(Predicate[]::new));
        };
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Path<Comparable> asComparable(Path<?> path) { return (Path) path; }

    private static Object cast(Path<?> path, Object val) {
        if (val == null) return null;
        Class<?> t = path.getJavaType();
        if (Number.class.isAssignableFrom(t)) {
            if (t == Long.class)    return Long.valueOf(String.valueOf(val));
            if (t == Integer.class) return Integer.valueOf(String.valueOf(val));
            if (t == Double.class)  return Double.valueOf(String.valueOf(val));
        }
        if ("java.time.Instant".equals(t.getName())) return java.time.Instant.parse(String.valueOf(val));
        return Objects.toString(val);
    }

    @Override
    @Transactional
    public void adjust(Long tenantId, Long productId, int quantityDelta, Long currentUserId) {
        TenantContext.set(tenantId.toString());
        try {
            if (currentUserId == null) throw new BadCredentialsException();

            Inventory inv = inventoryRepo.findByProductId(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Inventory for product " + productId));

            int current = inv.getStockAmount() == null ? 0 : inv.getStockAmount();
            int next = current + quantityDelta;
            inv.setStockAmount(next);

            appendLedger(inv, quantityDelta, currentUserId, null);
        } finally {
            TenantContext.clear();
        }
    }

    @Override
    public List<InventoryResp> listAll(Long tenantId) {
        TenantContext.set(tenantId.toString());
        try {
            List<Inventory> inventories = inventoryRepo.findAll();
            return inventories.stream()
                    .map(InventoryServiceImpl::toResp)
                    .toList();
        } finally {
            TenantContext.clear();
        }
    }

    private void appendLedger(Inventory inv, int delta, Long createdByUserId, Long refOrderItemId) {
        StockLedger row = new StockLedger();
        row.setRefInventory(inv);
        row.setQuantityDelta(delta);

        Long uid = createdByUserId != null ? createdByUserId : currentUserIdOrNull();
        if (uid == null) throw new BadCredentialsException();
        row.setCreatedBy(em.getReference(User.class, uid));

        if (refOrderItemId != null) {
            row.setRefOrderItem(em.getReference(OrderItem.class, refOrderItemId));
        }

        ledgerRepo.save(row);
    }

    private static Long currentUserIdOrNull() {
        var ctx = org.springframework.security.core.context.SecurityContextHolder.getContext();
        var auth = (ctx != null ? ctx.getAuthentication() : null);
        if (auth == null || !auth.isAuthenticated()
                || auth instanceof org.springframework.security.authentication.AnonymousAuthenticationToken) {
            return null;
        }
        Object p = auth.getPrincipal();
        if (p instanceof Long l) return l;
        if (p instanceof String s) {
            try { return Long.valueOf(s); } catch (NumberFormatException ignore) {}
        }
        return null;
    }
}
