package com.elec5619.stockflow.service.implemantation;

import com.elec5619.stockflow.dto.OrderStatusHistoryResp;
import com.elec5619.stockflow.dto.SearchReq;
import com.elec5619.stockflow.entity.OrderStatusHistory;
import com.elec5619.stockflow.entity.type.OrderStatus;
import com.elec5619.stockflow.error.ResourceNotFoundException;
import com.elec5619.stockflow.repository.OrderStatusHistoryRepository;
import com.elec5619.stockflow.service.OrderStatusHistoryService;
import com.elec5619.stockflow.tool.TenantContext;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderStatusHistoryServiceImpl implements OrderStatusHistoryService {

    private final OrderStatusHistoryRepository repo;

    @Override
    public Page<OrderStatusHistoryResp> search(Long tenantId, SearchReq req, Pageable pageable) {
        String existed = TenantContext.get();
        if (existed == null && tenantId != null) TenantContext.set(String.valueOf(tenantId));
        try {
            Specification<OrderStatusHistory> spec = (root, query, cb) -> {
                var orderJoin = root.join("order", JoinType.LEFT);
                var userJoin = root.join("user", JoinType.LEFT);
                Predicate p = cb.conjunction();

                if (req != null && req.filterModel() != null && req.filterModel().items() != null) {
                    for (SearchReq.FilterItem f : req.filterModel().items()) {
                        if (f == null || f.field() == null) continue;
                        String field = f.field().toLowerCase(Locale.ROOT);
                        String op = (f.operator() == null ? "eq" : f.operator()).toLowerCase(Locale.ROOT);
                        Object raw = f.value();

                        Path<?> path = switch (field) {
                            case "id" -> root.get("id");
                            case "ref_order_id", "order_id" -> orderJoin.get("id");
                            case "to_status" -> root.get("toStatus");
                            case "created_at" -> root.get("createdAt");
                            case "created_by_id" -> userJoin.get("id");
                            case "created_by_name" -> userJoin.get("name");
                            default -> null;
                        };
                        if (path == null) continue;

                        Object v = coerceValue(path.getJavaType(), raw);

                        Predicate one;
                        switch (op) {
                            case "eq" -> one = cb.equal(path, v);
                            case "ne" -> one = cb.notEqual(path, v);
                            case "gt" -> one = cb.greaterThan((Path<Comparable>) path, (Comparable) v);
                            case "lt" -> one = cb.lessThan((Path<Comparable>) path, (Comparable) v);
                            case "gte" -> one = cb.greaterThanOrEqualTo((Path<Comparable>) path, (Comparable) v);
                            case "lte" -> one = cb.lessThanOrEqualTo((Path<Comparable>) path, (Comparable) v);
                            case "contains", "like" -> {
                                var s = cb.lower(path.as(String.class));
                                String sv = "%" + String.valueOf(v == null ? "" : v).toLowerCase(Locale.ROOT) + "%";
                                one = cb.like(s, sv);
                            }
                            case "startswith" -> {
                                var s = cb.lower(path.as(String.class));
                                String sv = String.valueOf(v == null ? "" : v).toLowerCase(Locale.ROOT) + "%";
                                one = cb.like(s, sv);
                            }
                            case "endswith" -> {
                                var s = cb.lower(path.as(String.class));
                                String sv = "%" + String.valueOf(v == null ? "" : v).toLowerCase(Locale.ROOT);
                                one = cb.like(s, sv);
                            }
                            default -> one = cb.conjunction();
                        }
                        p = cb.and(p, one);
                    }
                }

                if (req != null && req.filterModel() != null && req.filterModel().quickFilterValues() != null) {
                    var ors = new ArrayList<Predicate>();
                    for (String t : req.filterModel().quickFilterValues()) {
                        if (t == null || t.isBlank()) continue;
                        String token = t.trim().toLowerCase(Locale.ROOT);
                        try {
                            long oid = Long.parseLong(token);
                            ors.add(cb.equal(orderJoin.get("id"), oid));
                        } catch (NumberFormatException ignore) {}
                        try {
                            var st = OrderStatus.valueOf(token.toUpperCase(Locale.ROOT));
                            ors.add(cb.equal(root.get("toStatus"), st));
                        } catch (Exception ignore) {}
                        ors.add(cb.like(cb.lower(userJoin.get("name")), "%" + token + "%"));
                    }
                    if (!ors.isEmpty()) p = cb.and(p, cb.or(ors.toArray(Predicate[]::new)));
                }

                return p;
            };

            Page<OrderStatusHistory> page = repo.findAll(spec, pageable);
            return page.map(OrderStatusHistoryResp::fromEntity);
        } finally {
            if (existed == null) TenantContext.clear();
        }
    }

    @Override
    public OrderStatusHistoryResp getOne(Long tenantId, Long id) {
        String existed = TenantContext.get();
        if (existed == null && tenantId != null) TenantContext.set(String.valueOf(tenantId));
        try {
            OrderStatusHistory e = repo.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("History", id));
            return OrderStatusHistoryResp.fromEntity(e);
        } finally {
            if (existed == null) TenantContext.clear();
        }
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static Object coerceValue(Class<?> target, Object raw) {
        if (raw == null) return null;
        if (target.isInstance(raw)) return raw;
        String s = String.valueOf(raw).trim();
        if (s.isEmpty()) return null;
        try {
            if (target == Long.class) return Long.valueOf(s);
            if (target == Integer.class) return Integer.valueOf(s);
            if (target == String.class) return s;
            if (target == Instant.class) return Instant.parse(s);
            if (target.isEnum()) {
                return Enum.valueOf((Class<Enum>) target.asSubclass(Enum.class), s.toUpperCase(Locale.ROOT));
            }
        } catch (Exception ignore) {}
        return null;
    }
}
