package com.elec5619.stockflow.service.implemantation;

import com.elec5619.stockflow.dto.CreateOrderReq;
import com.elec5619.stockflow.dto.OrderResp;
import com.elec5619.stockflow.dto.PagedResult;
import com.elec5619.stockflow.dto.SearchReq;
import com.elec5619.stockflow.entity.*;
import com.elec5619.stockflow.entity.type.OrderStatus;
import com.elec5619.stockflow.error.BadCredentialsException;
import com.elec5619.stockflow.error.OrderStateException;
import com.elec5619.stockflow.error.ResourceNotFoundException;
import com.elec5619.stockflow.error.ValidationException;
import com.elec5619.stockflow.error.InsufficientStockException;
import com.elec5619.stockflow.repository.*;
import com.elec5619.stockflow.service.OrderService;
import com.elec5619.stockflow.tool.TenantContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    private final SalesOrderRepository orderRepo;
    private final OrderItemRepository orderItemRepo;
    private final OrderStatusHistoryRepository oshRepo;
    private final ProductRepository productRepo;
    private final InventoryRepository inventoryRepo;
    private final StockLedgerRepository ledgerRepo;

    @PersistenceContext
    private EntityManager em;

    private static OrderResp toResp(SalesOrder o, List<OrderItem> items) {
        var list = new ArrayList<OrderResp.Item>();
        for (OrderItem it : items) {
            list.add(new OrderResp.Item(
                    it.getId(),
                    it.getProduct().getId(),
                    it.getProduct().getName(),
                    it.getQuantity(),
                    it.getUnitPrice()
            ));
        }
        return new OrderResp(o.getId(), o.getStatus(), o.getAddress(), o.getCreatedAt(), o.getUpdatedAt(), list);
    }

    private List<OrderItem> loadItems(SalesOrder o) {
        return orderItemRepo.findByOrder_Id(o.getId());
    }

    @Override
    public PagedResult<OrderResp> search(Long tenantId, SearchReq req, Pageable pageable) {
        String existed = TenantContext.get();
        if (existed == null && tenantId != null) TenantContext.set(String.valueOf(tenantId));
        try {
            Specification<SalesOrder> spec = (root, query, cb) -> cb.conjunction();

            if (req != null && req.filterModel() != null && req.filterModel().items() != null) {
                for (SearchReq.FilterItem f : req.filterModel().items()) {
                    if (f == null || f.field() == null) continue;
                    String field = f.field();
                    String op = (f.operator() == null ? "eq" : f.operator()).toLowerCase(Locale.ROOT);
                    Object raw = f.value();

                    spec = spec.and((root1, query1, cb1) -> {
                        Path<?> path = switch (field) {
                            case "id" -> root1.get("id");
                            case "status" -> root1.get("status");
                            case "address" -> root1.get("address");
                            case "created_at", "createdAt" -> root1.get("createdAt");
                            case "updated_at", "updatedAt" -> root1.get("updatedAt");
                            default -> null;
                        };
                        if (path == null) return cb1.conjunction();
                        Object v = coerceValue(path.getJavaType(), raw);
                        return switch (op) {
                            case "eq", "=" -> cb1.equal(path, v);
                            case "ne", "!=" -> cb1.notEqual(path, v);
                            case "gt", ">" -> (Comparable.class.isAssignableFrom(path.getJavaType()))
                                    ? cb1.greaterThan((Expression<? extends Comparable>) path, (Comparable) v)
                                    : cb1.conjunction();
                            case "lt", "<" -> (Comparable.class.isAssignableFrom(path.getJavaType()))
                                    ? cb1.lessThan((Expression<? extends Comparable>) path, (Comparable) v)
                                    : cb1.conjunction();
                            case "gte", ">=" -> (Comparable.class.isAssignableFrom(path.getJavaType()))
                                    ? cb1.greaterThanOrEqualTo((Expression<? extends Comparable>) path, (Comparable) v)
                                    : cb1.conjunction();
                            case "lte", "<=" -> (Comparable.class.isAssignableFrom(path.getJavaType()))
                                    ? cb1.lessThanOrEqualTo((Expression<? extends Comparable>) path, (Comparable) v)
                                    : cb1.conjunction();
                            case "in", "isin" -> {
                                @SuppressWarnings("unchecked")
                                Expression<Object> expr = (Expression<Object>) path;
                                var in = cb1.in(expr);
                                if (v instanceof Collection<?> col) {
                                    for (Object e : col) {
                                        in.value(e);
                                    }
                                } else if (v != null) {
                                    in.value(v);
                                }
                                yield in;
                            }
                            case "like", "contains", "startswith", "endswith" -> {
                                Expression<String> s = cb1.lower(path.as(String.class));
                                String sv = String.valueOf(v == null ? "" : v).toLowerCase(Locale.ROOT);
                                if ("startswith".equals(op)) sv = sv + "%";
                                else if ("endswith".equals(op)) sv = "%" + sv;
                                else sv = "%" + sv + "%";
                                yield cb1.like(s, sv);
                            }
                            case "isnull", "is_empty" -> cb1.isNull(path);
                            case "notnull", "is_not_empty" -> cb1.isNotNull(path);
                            default -> cb1.conjunction();
                        };
                    });
                }
            }

            if (req != null && req.filterModel() != null && req.filterModel().quickFilterValues() != null) {
                List<String> tokens = req.filterModel().quickFilterValues().stream()
                        .filter(s -> s != null && !s.isBlank())
                        .map(String::trim)
                        .toList();

                if (!tokens.isEmpty()) {
                    spec = spec.and((root1, query1, cb1) -> {
                        List<Predicate> ors = new ArrayList<>();
                        for (String t : tokens) {
                            try { ors.add(cb1.equal(root1.get("id"), Long.parseLong(t))); } catch (NumberFormatException ignore) {}
                            ors.add(cb1.like(cb1.lower(root1.get("address")), "%" + t.toLowerCase(Locale.ROOT) + "%"));
                            try { ors.add(cb1.equal(root1.get("status"), OrderStatus.valueOf(t.toUpperCase(Locale.ROOT)))); }
                            catch (Exception ignore) {}
                        }
                        return ors.isEmpty() ? cb1.conjunction() : cb1.or(ors.toArray(new Predicate[0]));
                    });
                }
            }

            Page<SalesOrder> page = orderRepo.findAll(spec, pageable);

            List<Long> ids = page.getContent().stream().map(SalesOrder::getId).toList();
            Map<Long, List<OrderItem>> itemsByOrder = new HashMap<>();
            if (!ids.isEmpty()) {
                for (OrderItem it : orderItemRepo.findAllByOrderIdInFetchProduct(ids)) {
                    itemsByOrder.computeIfAbsent(it.getOrder().getId(), k -> new ArrayList<>()).add(it);
                }
            }

            List<OrderResp> rows = page.getContent().stream()
                    .map(o -> toResp(o, itemsByOrder.getOrDefault(o.getId(), List.of())))
                    .collect(Collectors.toList());

            return new PagedResult<>(rows, page.getTotalElements());
        } finally {
            if (existed == null) TenantContext.clear();
        }
    }

    @Override
    public OrderResp getOne(Long tenantId, Long id) {
        String existed = TenantContext.get();
        if (existed == null && tenantId != null) TenantContext.set(String.valueOf(tenantId));
        try {
            SalesOrder o = orderRepo.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Order", id));
            return toResp(o, loadItems(o));
        } finally {
            if (existed == null) TenantContext.clear();
        }
    }

    @Override
    @Transactional
    public OrderResp createDraft(CreateOrderReq req, Long userId) {
        Long tenantId = currentTenantId();
        TenantContext.set(String.valueOf(tenantId));
        try {
            SalesOrder o = new SalesOrder();
            o.setStatus(OrderStatus.NOT_STARTED);
            o.setAddress(req.address().trim());
            o = orderRepo.save(o);

            List<OrderItem> items = new ArrayList<>();
            for (CreateOrderReq.Item it : req.items()) {
                Product p = productRepo.findById(it.productId())
                        .orElseThrow(() -> new ResourceNotFoundException("Product", it.productId()));
                OrderItem oi = new OrderItem();
                oi.setOrder(o);
                oi.setProduct(p);
                oi.setQuantity(it.quantity());
                oi.setUnitPrice(p.getPrice());
                items.add(orderItemRepo.save(oi));
            }

            writeStatusHistory(o, userId, OrderStatus.NOT_STARTED);
            return toResp(o, items);
        } finally {
            TenantContext.clear();
        }
    }

    @Override
    @Transactional
    public OrderResp submit(Long orderId, Long userId) {
        Long tenantId = currentTenantId();
        TenantContext.set(String.valueOf(tenantId));
        try {
            SalesOrder o = orderRepo.findById(orderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));

            if (o.getStatus() != OrderStatus.NOT_STARTED) {
                throw new OrderStateException("Only NOT_STARTED order can be submitted");
            }

            o.setStatus(OrderStatus.IN_PROGRESS);
            orderRepo.save(o);
            writeStatusHistory(o, userId, OrderStatus.IN_PROGRESS);
            return toResp(o, loadItems(o));
        } finally {
            TenantContext.clear();
        }
    }

    @Override
    @Transactional
    public OrderResp complete(Long orderId, Long userId) {
        Long tenantId = currentTenantId();
        TenantContext.set(String.valueOf(tenantId));
        try {
            SalesOrder o = orderRepo.findById(orderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));

            if (o.getStatus() != OrderStatus.IN_PROGRESS) {
                throw new OrderStateException("Only IN_PROGRESS order can be completed");
            }

            Long uid = (userId != null) ? userId : currentUserIdOrNull();
            if (uid == null) throw new BadCredentialsException();

            List<OrderItem> items = orderItemRepo.findByOrder_Id(orderId);

            for (OrderItem it : items) {
                if (ledgerRepo.existsByRefOrderItem_Id(it.getId())) {
                    continue;
                }
                Inventory inv = inventoryRepo.findForUpdateByProductId(it.getProduct().getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Inventory for product " + it.getProduct().getId()));

                int cur = inv.getStockAmount() == null ? 0 : inv.getStockAmount();
                int next = cur - it.getQuantity();
                if (next < 0) {
                    throw new InsufficientStockException(it.getProduct().getId());
                }
                inv.setStockAmount(next);
                inventoryRepo.save(inv);

                StockLedger sl = new StockLedger();
                sl.setRefInventory(inv);
                sl.setRefOrderItem(it);
                sl.setQuantityDelta(-it.getQuantity());
                sl.setCreatedBy(em.getReference(User.class, uid));
                ledgerRepo.save(sl);
            }

            o.setStatus(OrderStatus.COMPLETED);
            orderRepo.save(o);
            writeStatusHistory(o, uid, OrderStatus.COMPLETED);
            return toResp(o, items);
        } finally {
            TenantContext.clear();
        }
    }

    @Override
    @Transactional
    public OrderResp cancel(Long orderId, Long userId) {
        Long tenantId = currentTenantId();
        TenantContext.set(String.valueOf(tenantId));
        try {
            SalesOrder o = orderRepo.findById(orderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));

            if (o.getStatus() != OrderStatus.IN_PROGRESS) {
                throw new OrderStateException("Only IN_PROGRESS order can be cancelled to NOT_STARTED");
            }

            o.setStatus(OrderStatus.NOT_STARTED);
            orderRepo.save(o);
            writeStatusHistory(o, userId, OrderStatus.NOT_STARTED);
            return toResp(o, loadItems(o));
        } finally {
            TenantContext.clear();
        }
    }

    @Override
    @Transactional
    public OrderResp update(Long orderId, CreateOrderReq req, Long userId) {
        Long tenantId = currentTenantId();
        TenantContext.set(String.valueOf(tenantId));
        try {
            SalesOrder o = orderRepo.findById(orderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));

            if (o.getStatus() != OrderStatus.NOT_STARTED) {
                if (req.items() != null && !req.items().isEmpty()) {
                    throw new OrderStateException("Only NOT_STARTED order can edit items/address");
                }
            } else {
                o.setAddress(req.address().trim());
                o.setUpdatedAt(Instant.now());
                orderRepo.save(o);

                orderItemRepo.deleteByOrder_Id(orderId);
                List<OrderItem> items = new ArrayList<>();
                for (CreateOrderReq.Item it : req.items()) {
                    Product p = productRepo.findById(it.productId())
                            .orElseThrow(() -> new ResourceNotFoundException("Product", it.productId()));
                    OrderItem oi = new OrderItem();
                    oi.setOrder(o);
                    oi.setProduct(p);
                    oi.setQuantity(it.quantity());
                    oi.setUnitPrice(p.getPrice());
                    items.add(orderItemRepo.save(oi));
                }
            }

            if (req.status() != null) {
                OrderStatus cur = o.getStatus();
                OrderStatus to;
                try { to = OrderStatus.valueOf(req.status().toUpperCase(Locale.ROOT)); }
                catch (IllegalArgumentException ex) {
                    throw new ValidationException("Invalid status: " + req.status());
                }

                if (to != cur) {
                    if (cur == OrderStatus.NOT_STARTED && to == OrderStatus.IN_PROGRESS) {
                        return submit(orderId, userId);
                    } else if (cur == OrderStatus.IN_PROGRESS && to == OrderStatus.COMPLETED) {
                        return complete(orderId, userId);
                    } else if (cur == OrderStatus.IN_PROGRESS && to == OrderStatus.NOT_STARTED) {
                        return cancel(orderId, userId);
                    } else if (cur == OrderStatus.NOT_STARTED && to == OrderStatus.COMPLETED) {
                        throw new OrderStateException("Unsupported transition: NOT_STARTED -> COMPLETED");
                    } else {
                        throw new OrderStateException("Unsupported transition: " + cur + " -> " + to);
                    }
                }
            }
            return toResp(o, loadItems(o));
        } finally {
            TenantContext.clear();
        }
    }

    @Override
    @Transactional
    public void delete(Long orderId, Long userId) {
        Long tenantId = currentTenantId();
        TenantContext.set(String.valueOf(tenantId));
        try {
            SalesOrder o = orderRepo.findById(orderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
            if (o.getStatus() != OrderStatus.NOT_STARTED) {
                throw new OrderStateException("Only NOT_STARTED order can be deleted");
            }
            orderItemRepo.deleteByOrder_Id(orderId);
            orderRepo.delete(o);
        } finally {
            TenantContext.clear();
        }
    }

    @Override
    public List<OrderResp> listAll(Long tenantId) {
        TenantContext.set(tenantId.toString());
        try {
            List<SalesOrder> orders = orderRepo.findAll(Sort.by(Sort.Order.desc("id")));
            return orders.stream()
                    .map(OrderServiceImpl::toResp)
                    .toList();
        } finally {
            TenantContext.clear();
        }
    }
    private static OrderResp toResp(SalesOrder o) {
        List<OrderResp.Item> items = o.getOrderItems().stream()
                .map(i -> new OrderResp.Item(
                        i.getId(),
                        i.getProduct().getId(),
                        i.getProduct().getName(),
                        i.getQuantity(),
                        i.getUnitPrice()
                ))
                .toList();

        return new OrderResp(
                o.getId(),
                o.getStatus(),
                o.getAddress(),
                o.getCreatedAt(),
                o.getUpdatedAt(),
                items
        );
    }

    private void writeStatusHistory(SalesOrder o, Long userId, OrderStatus to) {
        Long uid = (userId != null) ? userId : currentUserIdOrNull();
        if (uid == null) throw new BadCredentialsException();

        OrderStatusHistory h = new OrderStatusHistory();
        h.setOrder(o);
        h.setUser(em.getReference(User.class, uid));
        h.setToStatus(to);
        oshRepo.save(h);
    }

    private Long currentTenantId() {
        try { return Long.valueOf(TenantContext.get()); }
        catch (Exception ignore) { return 1L; }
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

    @SuppressWarnings({"unchecked","rawtypes"})
    private static Object coerceValue(Class<?> target, Object raw) {
        if (raw == null) return null;
        if (target.isInstance(raw)) return raw;
        String s = String.valueOf(raw).trim();
        if (s.isEmpty()) return null;
        try {
            if (target == Long.class) return Long.valueOf(s);
            if (target == Integer.class) return Integer.valueOf(s);
            if (target == String.class) return s;
            if (target.isEnum()) return Enum.valueOf((Class<Enum>) target.asSubclass(Enum.class), s.toUpperCase(Locale.ROOT));
            if (target == Instant.class) return Instant.parse(s);
        } catch (Exception ignore) {}
        return null;
    }
}
