package com.elec5619.stockflow.repository.query;

import com.elec5619.stockflow.dto.SearchReq;
import com.elec5619.stockflow.entity.Product;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductQuerySpecBuilderTest {

    @Test
    void buildSort_ShouldMapAliases_AndChain() {
        Sort sort = ProductQuerySpecBuilder.buildSort(List.of(
                new SearchReq.SortItem("created_at", "desc"), // unknown -> keep as is
                new SearchReq.SortItem("price", "asc"),
                new SearchReq.SortItem(null, "desc")
        ));
        assertNotNull(sort);
        assertTrue(sort.toString().contains("created_at: DESC"));
        assertTrue(sort.toString().contains("price: ASC"));
    }

    @Test
    void buildPageable_ShouldClampAndApplySort() {
        Sort sort = Sort.by(Sort.Direction.DESC, "price");
        Pageable p = ProductQuerySpecBuilder.buildPageable(new SearchReq.PaginationModel(-3, 999), sort);
        assertEquals(0, p.getPageNumber());
        assertEquals(200, p.getPageSize());
        assertEquals("price: DESC", p.getSort().toString());
    }

    @Test
    void mapField_ShouldHandleAliases() {
        assertEquals("name", ProductQuerySpecBuilder.mapField("name"));
        assertEquals("price", ProductQuerySpecBuilder.mapField("price"));
        assertEquals("id", ProductQuerySpecBuilder.mapField(null));
    }

    @Test
    @SuppressWarnings("unchecked")
    void buildSpecification_ShouldCreatePredicates_ForOperators() {
        // Arrange mocks for criteria
        Root<Product> root = mock(Root.class);
        CriteriaQuery<Object> cq = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Path<Long> idPath = mock(Path.class);
        Path<String> namePath = mock(Path.class);
        Path<BigDecimal> pricePath = mock(Path.class);

        when(root.get("id")).thenReturn((Path) idPath);
        when(root.get("name")).thenReturn((Path) namePath);
        when(root.get("price")).thenReturn((Path) pricePath);

        when(idPath.getJavaType()).thenReturn((Class) Long.class);
        when(namePath.getJavaType()).thenReturn((Class) String.class);
        when(pricePath.getJavaType()).thenReturn((Class) BigDecimal.class);

        when(cb.conjunction()).thenReturn(mock(jakarta.persistence.criteria.Predicate.class));

        // build filters
        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem("id", "eq", "1"),
                new SearchReq.FilterItem("name", "like", "foo"),
                new SearchReq.FilterItem("price", ">", "10.5"),
                new SearchReq.FilterItem("unknown", "eq", "x")
        );
        Specification<Product> spec = ProductQuerySpecBuilder.buildSpecification(new SearchReq.FilterModel(items, null));

        // Act - simply call toPredicate; we only verify interaction paths are reachable, not RDBMS behaviour
        spec.toPredicate(root, cq, cb);

        // Assert interactions
        verify(root, atLeastOnce()).get("id");
        verify(root, atLeastOnce()).get("name");
        verify(root, atLeastOnce()).get("price");
    }
}


