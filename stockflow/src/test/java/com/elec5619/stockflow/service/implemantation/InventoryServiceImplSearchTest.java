package com.elec5619.stockflow.service.implemantation;

import com.elec5619.stockflow.dto.InventoryResp;
import com.elec5619.stockflow.dto.PagedResult;
import com.elec5619.stockflow.dto.SearchReq;
import com.elec5619.stockflow.entity.Inventory;
import com.elec5619.stockflow.entity.Product;
import com.elec5619.stockflow.repository.InventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class InventoryServiceImplSearchTest {

    @Mock
    private InventoryRepository inventoryRepo;

    @InjectMocks
    private InventoryServiceImpl inventoryService;

    private Long tenantId;
    private Inventory inventory;
    private Product product;

    @BeforeEach
    void setUp() {
        tenantId = 1L;

        product = new Product();
        product.setId(100L);
        product.setName("Test Product");
        product.setCategory("Category1");
        product.setSupplier("Supplier1");
        product.setPrice(new BigDecimal("99.99"));

        inventory = new Inventory();
        inventory.setId(1L);
        inventory.setProduct(product);
        inventory.setReorderPoint(10);
        inventory.setSafetyLevel(5);
        inventory.setStockAmount(50);
        inventory.setCreatedAt(Instant.now());
        inventory.setUpdatedAt(Instant.now());
    }

    @Test
    void search_shouldCover_operators_and_quickFilter() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        when(inventoryRepo.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(inventory), pageable, 1));

        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem("productId", "eq", 100L),
                new SearchReq.FilterItem("productName", "like", "Test"),
                new SearchReq.FilterItem("reorderPoint", "gt", 5),
                new SearchReq.FilterItem("safetyLevel", "gte", 5),
                new SearchReq.FilterItem("stockAmount", "lt", 100),
                new SearchReq.FilterItem("stockAmount", "lte", 50),
                new SearchReq.FilterItem("productId", "ne", 200L),
                new SearchReq.FilterItem("productId", "in", List.of(100L, 101L)),
                new SearchReq.FilterItem("productName", "isempty", null),
                new SearchReq.FilterItem("productName", "isnotempty", null)
        );
        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(items, List.of("Test", "100")),
                List.of()
        );

        // Act
        PagedResult<InventoryResp> result = inventoryService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.items().size());
        verify(inventoryRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_shouldHandle_differentFieldNames() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        when(inventoryRepo.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(inventory), pageable, 1));

        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem("id", "eq", 100L),
                new SearchReq.FilterItem("product_id", "eq", 100L),
                new SearchReq.FilterItem("product_name", "like", "Test"),
                new SearchReq.FilterItem("reorder_point", "gt", 5),
                new SearchReq.FilterItem("safety_level", "gte", 5),
                new SearchReq.FilterItem("stock_amount", "lt", 100),
                new SearchReq.FilterItem("onHand", "lte", 50),
                new SearchReq.FilterItem("created_at", "gt", Instant.parse("2024-01-01T00:00:00Z")),
                new SearchReq.FilterItem("updated_at", "lt", Instant.parse("2025-01-01T00:00:00Z"))
        );
        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(items, List.of()),
                List.of()
        );

        // Act
        PagedResult<InventoryResp> result = inventoryService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(inventoryRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_shouldHandle_quickFilterWithDigits() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        when(inventoryRepo.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(inventory), pageable, 1));

        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(List.of(), List.of("100", "Test")),
                List.of()
        );

        // Act
        PagedResult<InventoryResp> result = inventoryService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(inventoryRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_shouldHandle_emptyQuickFilter() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        when(inventoryRepo.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(inventory), pageable, 1));

        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(List.of(), List.of("", "   ")),
                List.of()
        );

        // Act
        PagedResult<InventoryResp> result = inventoryService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(inventoryRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_shouldHandle_inOperatorWithList() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        when(inventoryRepo.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(inventory), pageable, 1));

        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem("productId", "in", List.of(100L, 101L, 102L))
        );
        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(items, List.of()),
                List.of()
        );

        // Act
        PagedResult<InventoryResp> result = inventoryService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(inventoryRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_shouldHandle_inOperatorWithCommaSeparated() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        when(inventoryRepo.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(inventory), pageable, 1));

        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem("productId", "in", "100,101,102")
        );
        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(items, List.of()),
                List.of()
        );

        // Act
        PagedResult<InventoryResp> result = inventoryService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(inventoryRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_shouldHandle_nullFilterValues() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        when(inventoryRepo.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(inventory), pageable, 1));

        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem("productId", "eq", null),
                new SearchReq.FilterItem("productName", "like", ""),
                new SearchReq.FilterItem("productName", "isempty", null),
                new SearchReq.FilterItem("productName", "isnotempty", null)
        );
        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(items, List.of()),
                List.of()
        );

        // Act
        PagedResult<InventoryResp> result = inventoryService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(inventoryRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_shouldHandle_nullRequest() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        when(inventoryRepo.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(inventory), pageable, 1));

        // Act
        PagedResult<InventoryResp> result = inventoryService.search(tenantId, null, pageable);

        // Assert
        assertNotNull(result);
        verify(inventoryRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_shouldHandle_likeWithPercentSigns() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        when(inventoryRepo.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(inventory), pageable, 1));

        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem("productName", "like", "%Test%"),
                new SearchReq.FilterItem("productName", "like", "Test%"),
                new SearchReq.FilterItem("productName", "like", "%Test")
        );
        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(items, List.of()),
                List.of()
        );

        // Act
        PagedResult<InventoryResp> result = inventoryService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(inventoryRepo).findAll(any(Specification.class), eq(pageable));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Test
    void buildSpec_toPredicate_ShouldExecuteBranches() {
        // Arrange
        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem("id", "eq", 100L),
                new SearchReq.FilterItem("productId", "in", List.of(100L, 101L)),
                new SearchReq.FilterItem("productName", "like", "Test"),
                new SearchReq.FilterItem("reorderPoint", "gt", 5),
                new SearchReq.FilterItem("safetyLevel", "gte", 5),
                new SearchReq.FilterItem("stockAmount", "lt", 200),
                new SearchReq.FilterItem("updatedAt", "lte", "2026-01-01T00:00:00Z"),
                new SearchReq.FilterItem("productName", "isempty", null),
                new SearchReq.FilterItem("productName", "isnotempty", null)
        );
        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(items, List.of("100", "Test")),
                List.of()
        );

        Specification<Inventory> spec = (Specification<Inventory>) ReflectionTestUtils
                .invokeMethod(inventoryService, "buildSpec", req);

        Root<Inventory> root = mock(Root.class);
        CriteriaQuery cq = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Predicate conj = mock(Predicate.class);
        when(cb.conjunction()).thenReturn(conj);
        when(cb.and(any(Predicate.class), any(Predicate.class))).thenReturn(conj);
        when(cb.or(any())).thenReturn(conj);

        // product paths
        Path productPath = mock(Path.class);
        Path productIdPath = mock(Path.class);
        Path productNamePath = mock(Path.class);
        when(root.get("product")).thenReturn(productPath);
        when(productPath.get("id")).thenReturn(productIdPath);
        when(productPath.get("name")).thenReturn(productNamePath);
        when(productIdPath.getJavaType()).thenReturn((Class) Long.class);
        when(productNamePath.getJavaType()).thenReturn((Class) String.class);
        when(productNamePath.as(String.class)).thenReturn(productNamePath);

        // numeric paths
        Path idPath = mock(Path.class);
        Path reorderPointPath = mock(Path.class);
        Path safetyLevelPath = mock(Path.class);
        Path stockAmountPath = mock(Path.class);
        when(root.get("id")).thenReturn(idPath);
        when(root.get("reorderPoint")).thenReturn(reorderPointPath);
        when(root.get("safetyLevel")).thenReturn(safetyLevelPath);
        when(root.get("stockAmount")).thenReturn(stockAmountPath);
        when(idPath.getJavaType()).thenReturn((Class) Long.class);
        when(reorderPointPath.getJavaType()).thenReturn((Class) Integer.class);
        when(safetyLevelPath.getJavaType()).thenReturn((Class) Integer.class);
        when(stockAmountPath.getJavaType()).thenReturn((Class) Integer.class);

        // temporal paths
        Path createdAtPath = mock(Path.class);
        Path updatedAtPath = mock(Path.class);
        when(root.get("createdAt")).thenReturn(createdAtPath);
        when(root.get("updatedAt")).thenReturn(updatedAtPath);
        when(createdAtPath.getJavaType()).thenReturn((Class) java.time.Instant.class);
        when(updatedAtPath.getJavaType()).thenReturn((Class) java.time.Instant.class);

        // cb primitives
        Predicate p = conj;
        when(cb.equal(any(), any())).thenReturn(p);
        when(cb.notEqual(any(), any())).thenReturn(p);
        when(cb.like(any(), anyString())).thenReturn(p);
        when(cb.isNull(any())).thenReturn(p);
        when(cb.isNotNull(any())).thenReturn(p);
        when(cb.greaterThan(any(Path.class), any(Comparable.class))).thenReturn(p);
        when(cb.greaterThanOrEqualTo(any(Path.class), any(Comparable.class))).thenReturn(p);
        when(cb.lessThan(any(Path.class), any(Comparable.class))).thenReturn(p);
        when(cb.lessThanOrEqualTo(any(Path.class), any(Comparable.class))).thenReturn(p);
        CriteriaBuilder.In inMock = mock(CriteriaBuilder.In.class);
        when(cb.in(any(Expression.class))).thenReturn(inMock);
        when(inMock.value(any())).thenReturn(inMock);

        // Act
        spec.toPredicate(root, cq, cb);
    }
}

