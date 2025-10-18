package com.elec5619.stockflow.service.implemantation;

import com.elec5619.stockflow.dto.PagedResult;
import com.elec5619.stockflow.dto.SearchReq;
import com.elec5619.stockflow.dto.StockLedgerResp;
import com.elec5619.stockflow.entity.Inventory;
import com.elec5619.stockflow.entity.OrderItem;
import com.elec5619.stockflow.entity.StockLedger;
import com.elec5619.stockflow.entity.User;
import com.elec5619.stockflow.error.ResourceNotFoundException;
import com.elec5619.stockflow.repository.StockLedgerRepository;
import com.elec5619.stockflow.service.StockLedgerService;
import com.elec5619.stockflow.tool.TenantContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Fetch;
import jakarta.persistence.criteria.FetchParent;
import jakarta.persistence.criteria.JoinType;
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
public class StockLedgerServiceImpl implements StockLedgerService {

    private final StockLedgerRepository repo;

    @PersistenceContext
    private EntityManager em;

    private static StockLedgerResp toResp(StockLedger r) {
        var inv = r.getRefInventory();
        Long productId   = inv != null && inv.getProduct() != null ? inv.getProduct().getId()   : null;
        String productNm = inv != null && inv.getProduct() != null ? inv.getProduct().getName() : null;

        Long operatorId  = r.getCreatedBy() == null ? null : r.getCreatedBy().getId();
        String operator  = r.getCreatedBy() == null ? "SYSTEM" : r.getCreatedBy().getName();

        Long refOrderId = null;
        if (r.getRefOrderItem() != null && r.getRefOrderItem().getOrder() != null) {
            refOrderId = r.getRefOrderItem().getOrder().getId();
        }

        return new StockLedgerResp(
                r.getId(),
                productId,
                productNm,
                refOrderId,
                operatorId,
                operator,
                r.getCreatedAt(),
                r.getQuantityDelta()
        );
    }

    @Override
    public PagedResult<StockLedgerResp> search(Long tenantId, SearchReq req, Pageable pageable) {
        String existed = TenantContext.get();
        if (existed == null && tenantId != null) {
            TenantContext.set(String.valueOf(tenantId));
        }
        try {
            Specification<StockLedger> spec = Specification.allOf(withFetch(), buildSpec(req));
            Page<StockLedger> page = repo.findAll(spec, pageable);


            List<StockLedgerResp> rows = page.getContent().stream().map(sl -> {
                Long productId = (sl.getRefInventory() != null && sl.getRefInventory().getProduct() != null)
                        ? sl.getRefInventory().getProduct().getId() : null;
                String productName = (sl.getRefInventory() != null && sl.getRefInventory().getProduct() != null)
                        ? sl.getRefInventory().getProduct().getName() : null;

                Long refOrderId = (sl.getRefOrderItem() != null && sl.getRefOrderItem().getOrder() != null)
                        ? sl.getRefOrderItem().getOrder().getId() : null;

                Long operatorId = sl.getCreatedBy() == null ? null : sl.getCreatedBy().getId();
                String operatorName = sl.getCreatedBy() == null ? "SYSTEM" : sl.getCreatedBy().getName();

                return new StockLedgerResp(
                        sl.getId(),
                        productId,
                        productName,
                        refOrderId,
                        operatorId,
                        operatorName,
                        sl.getCreatedAt(),
                        sl.getQuantityDelta()
                );
            }).toList();

            return new PagedResult<>(rows, page.getTotalElements());
        } finally {
            if (existed == null) TenantContext.clear();
        }
    }

    @Override
    public StockLedgerResp getOne(Long tenantId, Long id) {
        TenantContext.set(String.valueOf(tenantId));
        try {
            StockLedger r = repo.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Ledger", id));
            return toResp(r);
        } finally {
            TenantContext.clear();
        }
    }

    @Override
    @Transactional
    public void append(Long tenantId, Inventory inv, Integer delta, Long createdById) {
        TenantContext.set(String.valueOf(tenantId));
        try {
            StockLedger sl = new StockLedger();
            sl.setRefInventory(inv);
            sl.setQuantityDelta(delta == null ? 0 : delta);
            if (createdById != null) {
                sl.setCreatedBy(em.getReference(User.class, createdById));
            }
            repo.save(sl);
        } finally {
            TenantContext.clear();
        }
    }

    private Specification<StockLedger> withFetch() {
        return (root, query, cb) -> {
            Class<?> rt = query.getResultType();
            if (rt != Long.class && rt != long.class) {
                Fetch<?, ?> fInv = root.fetch("refInventory", JoinType.LEFT);
                ((FetchParent<?, ?>) fInv).fetch("product", JoinType.LEFT);
                root.fetch("createdBy", JoinType.LEFT);
                Fetch<?, ?> fItem = root.fetch("refOrderItem", JoinType.LEFT);
                ((FetchParent<?, ?>) fItem).fetch("order", JoinType.LEFT);
                query.distinct(true);
            }
            return cb.conjunction();
        };
    }

    private Specification<StockLedger> buildSpec(SearchReq req) {
        return (root, query, cb) -> {
            List<Predicate> ands = new ArrayList<>();

            if (req != null && req.filterModel() != null && req.filterModel().items() != null) {
                for (var f : req.filterModel().items()) {
                    String field = String.valueOf(f.field());
                    String op = String.valueOf(f.operator()).toLowerCase();
                    Object val = f.value();

                    boolean isEmptyOp = "isempty".equals(op) || "isnotempty".equals(op);
                    if (!isEmptyOp && (val == null || "".equals(val))) continue;

                    Path<?> path = switch (field) {
                        case "id" -> root.get("id");
                        case "productId", "product_id" -> root.get("refInventory").get("product").get("id");
                        case "productName", "product_name" -> root.get("refInventory").get("product").get("name");
                        case "operatorId", "operator_id" -> root.get("createdBy").get("id");
                        case "operatorName", "operator_name" -> root.get("createdBy").get("name");
                        case "createdAt", "created_at" -> root.get("createdAt");
                        case "quantityDelta", "quantity_delta" -> root.get("quantityDelta");
                        default -> null;
                    };
                    if (path == null) continue;

                    Predicate p = switch (op) {
                        case "eq"  -> cb.equal(path, cast(path, val));
                        case "ne"  -> cb.notEqual(path, cast(path, val));
                        case "gt"  -> cb.greaterThan(asComparable(path), (Comparable) cast(path, val));
                        case "lt"  -> cb.lessThan(asComparable(path), (Comparable) cast(path, val));
                        case "gte" -> cb.greaterThanOrEqualTo(asComparable(path), (Comparable) cast(path, val));
                        case "lte" -> cb.lessThanOrEqualTo(asComparable(path), (Comparable) cast(path, val));
                        case "in"  -> {
                            @SuppressWarnings("unchecked")
                            Expression<Object> expr = (Expression<Object>) path;
                            var in = cb.in(expr);
                            if (val instanceof Iterable<?> it) for (Object v : it) in.value(cast(path, v));
                            else for (String v : String.valueOf(val).split(",")) in.value(cast(path, v.trim()));
                            yield in;
                        }
                        case "like" -> {
                            String s = String.valueOf(val);
                            if (!s.startsWith("%")) s = "%" + s;
                            if (!s.endsWith("%"))   s = s + "%";
                            yield cb.like(path.as(String.class), s);
                        }
                        case "isempty" -> path.getJavaType() == String.class
                                ? cb.or(cb.isNull(path), cb.equal(path.as(String.class), ""))
                                : cb.isNull(path);
                        case "isnotempty" -> path.getJavaType() == String.class
                                ? cb.and(cb.isNotNull(path), cb.notEqual(path.as(String.class), ""))
                                : cb.isNotNull(path);
                        default -> null;
                    };
                    if (p != null) ands.add(p);
                }
            }

            if (req != null && req.filterModel() != null && req.filterModel().quickFilterValues() != null) {
                for (String token : req.filterModel().quickFilterValues()) {
                    if (token == null || token.isBlank()) continue;
                    var ors = new ArrayList<Predicate>();
                    ors.add(cb.like(root.get("refInventory").get("product").get("name"), "%" + token + "%"));
                    if (token.chars().allMatch(Character::isDigit)) {
                        Long n = Long.parseLong(token);
                        ors.add(cb.equal(root.get("refInventory").get("product").get("id"), n));
                    }
                    ands.add(cb.or(ors.toArray(Predicate[]::new)));
                }
            }

            return ands.isEmpty() ? cb.conjunction() : cb.and(ands.toArray(Predicate[]::new));
        };
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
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
}
