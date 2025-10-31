package com.elec5619.stockflow.repository.query;

import com.elec5619.stockflow.dto.SearchReq;
import com.elec5619.stockflow.entity.Inventory;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InventoryQuerySpecBuilderTest {

    @Test
    void buildSort_ShouldMapAliases() {
        Sort s = InventoryQuerySpecBuilder.buildSort(List.of(
                new SearchReq.SortItem("product_id", "desc"),
                new SearchReq.SortItem("reorder_point", "asc"),
                new SearchReq.SortItem("unknown", "asc")
        ));
        assertTrue(s.toString().contains("product.id: DESC"));
        assertTrue(s.toString().contains("reorderPoint: ASC"));
    }

    @Test
    void buildPageable_ShouldClamp() {
        Pageable p = InventoryQuerySpecBuilder.buildPageable(new SearchReq.PaginationModel(-1, 9999), Sort.unsorted());
        assertEquals(0, p.getPageNumber());
        assertEquals(200, p.getPageSize());
    }

    @Test
    @SuppressWarnings("unchecked")
    void buildSpecification_ShouldCreatePredicates() {
        Root<Inventory> root = mock(Root.class);
        CriteriaQuery<Object> cq = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Path<Long> pid = mock(Path.class);
        Path<Integer> rp = mock(Path.class);
        Path<Instant> ca = mock(Path.class);
        when(root.get("product").get("id")).thenReturn((Path) pid);
        when(root.get("reorderPoint")).thenReturn((Path) rp);
        when(root.get("createdAt")).thenReturn((Path) ca);
        when(pid.getJavaType()).thenReturn((Class) Long.class);
        when(rp.getJavaType()).thenReturn((Class) Integer.class);
        when(ca.getJavaType()).thenReturn((Class) Instant.class);
        when(cb.conjunction()).thenReturn(mock(jakarta.persistence.criteria.Predicate.class));

        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem("product_id", "eq", "1"),
                new SearchReq.FilterItem("reorder_point", ">", "5"),
                new SearchReq.FilterItem("created_at", "<", Instant.now().toString())
        );
        Specification<Inventory> spec = InventoryQuerySpecBuilder.buildSpecification(new SearchReq.FilterModel(items, null));
        spec.toPredicate(root, cq, cb);

        verify(root, atLeastOnce()).get("product");
        verify(root, atLeastOnce()).get("reorderPoint");
        verify(root, atLeastOnce()).get("createdAt");
    }
}


