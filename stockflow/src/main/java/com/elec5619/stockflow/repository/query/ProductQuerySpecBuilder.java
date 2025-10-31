package com.elec5619.stockflow.repository.query;

import com.elec5619.stockflow.dto.SearchReq;
import com.elec5619.stockflow.entity.Product;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Small, pure Java builder to assemble Sort/Pageable and Specification for Product.
 * This class contains the conditional/branch logic so unit tests can cover it
 * without spinning up Spring or a database.
 */
public final class ProductQuerySpecBuilder {

    private ProductQuerySpecBuilder() {}

    public static Sort buildSort(List<SearchReq.SortItem> sortModel) {
        if (sortModel == null || sortModel.isEmpty()) {
            return Sort.unsorted();
        }
        Sort result = Sort.unsorted();
        for (SearchReq.SortItem s : sortModel) {
            if (s == null || s.field() == null) continue;
            String mapped = mapField(s.field());
            Sort.Direction dir = "desc".equalsIgnoreCase(String.valueOf(s.sort()))
                    ? Sort.Direction.DESC : Sort.Direction.ASC;
            result = result.and(Sort.by(dir, mapped));
        }
        return result;
    }

    public static Pageable buildPageable(SearchReq.PaginationModel pm, Sort sort) {
        int page = 0;
        int size = 20;
        if (pm != null) {
            if (pm.page() != null) page = Math.max(0, pm.page());
            if (pm.pageSize() != null) size = Math.min(Math.max(1, pm.pageSize()), 200);
        }
        return PageRequest.of(page, size, sort == null ? Sort.unsorted() : sort);
    }

    public static String mapField(String field) {
        if (field == null) return "id";
        switch (field.toLowerCase(Locale.ROOT)) {
            case "id": return "id";
            case "name": return "name";
            case "category": return "category";
            case "supplier": return "supplier";
            case "price": return "price";
            default: return field; // fallback
        }
    }

    /**
     * Build a Specification for Product using a tiny subset of operators for unit testing
     */
    public static Specification<Product> buildSpecification(SearchReq.FilterModel filterModel) {
        return (root, query, cb) -> {
            List<jakarta.persistence.criteria.Predicate> ands = new ArrayList<>();
            if (filterModel != null && filterModel.items() != null) {
                for (SearchReq.FilterItem it : filterModel.items()) {
                    if (it == null || it.field() == null) continue;
                    String f = mapField(it.field());
                    String op = String.valueOf(it.operator() == null ? "eq" : it.operator()).toLowerCase(Locale.ROOT);
                    Object raw = it.value();
                    Path<?> path;
                    switch (f) {
                        case "id": path = root.get("id"); break;
                        case "name": path = root.get("name"); break;
                        case "category": path = root.get("category"); break;
                        case "supplier": path = root.get("supplier"); break;
                        case "price": path = root.get("price"); break;
                        default: path = null; // ignore unknown
                    }
                    if (path == null) continue;

                    Object coerced = coerce(path.getJavaType(), raw);
                    switch (op) {
                        case "eq":
                        case "=":
                            ands.add(cb.equal(path, coerced));
                            break;
                        case "ne":
                        case "!=":
                            ands.add(cb.notEqual(path, coerced));
                            break;
                        case "gt":
                        case ">":
                            if (Comparable.class.isAssignableFrom(path.getJavaType())) {
                                ands.add(cb.greaterThan((Expression<? extends Comparable>) path, (Comparable) coerced));
                            }
                            break;
                        case "lt":
                        case "<":
                            if (Comparable.class.isAssignableFrom(path.getJavaType())) {
                                ands.add(cb.lessThan((Expression<? extends Comparable>) path, (Comparable) coerced));
                            }
                            break;
                        case "like":
                            Expression<String> s = cb.lower(path.as(String.class));
                            String pat = String.valueOf(Objects.toString(coerced, "")).toLowerCase(Locale.ROOT);
                            ands.add(cb.like(s, "%" + pat + "%"));
                            break;
                        default:
                            // ignore unknown operator
                    }
                }
            }
            return ands.isEmpty() ? cb.conjunction() : cb.and(ands.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
    }

    private static Object coerce(Class<?> type, Object raw) {
        if (raw == null) return null;
        if (type.isInstance(raw)) return raw;
        String s = String.valueOf(raw).trim();
        if (s.isEmpty()) return null;
        try {
            if (type == Long.class) return Long.valueOf(s);
            if (type == String.class) return s;
            if (type == BigDecimal.class) return new BigDecimal(s);
        } catch (Exception ignore) {}
        return null;
    }
}


