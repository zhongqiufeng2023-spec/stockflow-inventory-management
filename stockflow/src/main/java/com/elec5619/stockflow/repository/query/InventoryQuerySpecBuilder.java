package com.elec5619.stockflow.repository.query;

import com.elec5619.stockflow.dto.SearchReq;
import com.elec5619.stockflow.entity.Inventory;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class InventoryQuerySpecBuilder {
    private InventoryQuerySpecBuilder() {}

    public static Sort buildSort(List<SearchReq.SortItem> sortModel) {
        if (sortModel == null || sortModel.isEmpty()) return Sort.unsorted();
        Sort result = Sort.unsorted();
        for (SearchReq.SortItem s : sortModel) {
            if (s == null || s.field() == null) continue;
            String f = mapField(s.field());
            Sort.Direction dir = "desc".equalsIgnoreCase(String.valueOf(s.sort()))
                    ? Sort.Direction.DESC : Sort.Direction.ASC;
            result = result.and(Sort.by(dir, f));
        }
        return result;
    }

    public static Pageable buildPageable(SearchReq.PaginationModel pm, Sort sort) {
        int page = 0, size = 20;
        if (pm != null) {
            if (pm.page() != null) page = Math.max(0, pm.page());
            if (pm.pageSize() != null) size = Math.min(Math.max(1, pm.pageSize()), 200);
        }
        return PageRequest.of(page, size, sort == null ? Sort.unsorted() : sort);
    }

    public static String mapField(String uiField) {
        if (uiField == null) return "product.id";
        switch (uiField.toLowerCase(Locale.ROOT)) {
            case "product_id":
            case "productid":
            case "id":
                return "product.id";
            case "reorder_point":
            case "reorderpoint":
                return "reorderPoint";
            case "safety_level":
            case "safetylevel":
                return "safetyLevel";
            case "stock_amount":
            case "stockamount":
            case "onhand":
                return "stockAmount";
            case "created_at":
            case "createdat":
                return "createdAt";
            case "updated_at":
            case "updatedat":
                return "updatedAt";
            default:
                return "product.id";
        }
    }

    @SuppressWarnings("unchecked")
    public static Specification<Inventory> buildSpecification(SearchReq.FilterModel fm) {
        return (root, query, cb) -> {
            List<jakarta.persistence.criteria.Predicate> ands = new ArrayList<>();
            if (fm != null && fm.items() != null) {
                for (SearchReq.FilterItem it : fm.items()) {
                    if (it == null || it.field() == null) continue;
                    String f = mapField(it.field());
                    String op = String.valueOf(it.operator() == null ? "eq" : it.operator()).toLowerCase(Locale.ROOT);
                    Object raw = it.value();

                    Path<?> path;
                    switch (f) {
                        case "product.id": path = root.get("product").get("id"); break;
                        case "reorderPoint": path = root.get("reorderPoint"); break;
                        case "safetyLevel": path = root.get("safetyLevel"); break;
                        case "stockAmount": path = root.get("stockAmount"); break;
                        case "createdAt": path = root.get("createdAt"); break;
                        case "updatedAt": path = root.get("updatedAt"); break;
                        default: path = null;
                    }
                    if (path == null) continue;
                    Object val = coerce(path.getJavaType(), raw);
                    switch (op) {
                        case "eq":
                            ands.add(cb.equal(path, val)); break;
                        case "ne":
                            ands.add(cb.notEqual(path, val)); break;
                        case ">":
                        case "gt":
                            if (Comparable.class.isAssignableFrom(path.getJavaType()))
                                ands.add(cb.greaterThan((Expression<? extends Comparable>) path, (Comparable) val));
                            break;
                        case "<":
                        case "lt":
                            if (Comparable.class.isAssignableFrom(path.getJavaType()))
                                ands.add(cb.lessThan((Expression<? extends Comparable>) path, (Comparable) val));
                            break;
                        default: // ignore unknown
                    }
                }
            }
            return ands.isEmpty() ? cb.conjunction() : cb.and(ands.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
    }

    private static Object coerce(Class<?> type, Object raw) {
        if (raw == null) return null;
        String s = String.valueOf(raw).trim();
        if (s.isEmpty()) return null;
        try {
            if (type == Long.class || type == long.class) return Long.valueOf(s);
            if (type == Integer.class || type == int.class) return Integer.valueOf(s);
            if (type == Instant.class) return Instant.parse(s);
        } catch (Exception ignore) {}
        return null;
    }
}


