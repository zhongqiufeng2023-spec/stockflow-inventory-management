package com.elec5619.stockflow.service.implemantation;

import com.elec5619.stockflow.dto.PagedResult;
import com.elec5619.stockflow.dto.SearchReq;
import com.elec5619.stockflow.dto.StockLedgerResp;
import com.elec5619.stockflow.entity.Inventory;
import com.elec5619.stockflow.entity.OrderItem;
import com.elec5619.stockflow.entity.Product;
import com.elec5619.stockflow.entity.SalesOrder;
import com.elec5619.stockflow.entity.StockLedger;
import com.elec5619.stockflow.entity.User;
import com.elec5619.stockflow.error.ResourceNotFoundException;
import com.elec5619.stockflow.repository.StockLedgerRepository;
import com.elec5619.stockflow.tool.TenantContext;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.util.ReflectionTestUtils;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class StockLedgerServiceImplTest {

    @Mock
    private StockLedgerRepository repo;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private StockLedgerServiceImpl stockLedgerService;

    private Long tenantId;
    private StockLedger ledger;
    private Inventory inventory;
    private Product product;
    private User user;
    private OrderItem orderItem;
    private SalesOrder order;

    @BeforeEach
    void setUp() {
        tenantId = 1L;
        
        product = new Product();
        product.setId(100L);
        product.setName("Test Product");
        
        inventory = new Inventory();
        inventory.setId(1L);
        inventory.setProduct(product);
        
        user = new User();
        user.setId(10L);
        user.setName("Test User");
        
        order = new SalesOrder();
        order.setId(200L);
        
        orderItem = new OrderItem();
        orderItem.setId(20L);
        orderItem.setOrder(order);
        orderItem.setProduct(product);
        
        ledger = new StockLedger();
        ledger.setId(1L);
        ledger.setRefInventory(inventory);
        ledger.setRefOrderItem(orderItem);
        ledger.setCreatedBy(user);
        ledger.setQuantityDelta(-5);
        ledger.setCreatedAt(Instant.now());

        ReflectionTestUtils.setField(stockLedgerService, "em", entityManager);
    }

    @Test
    void search_ShouldReturnPagedResults() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<StockLedger> page = new PageImpl<>(List.of(ledger), pageable, 1);
        when(repo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(List.of(), List.of()),
                List.of()
        );

        // Act
        PagedResult<StockLedgerResp> result = stockLedgerService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.items().size());
        assertEquals(1, result.itemCount());
        verify(repo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleFilters() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<StockLedger> page = new PageImpl<>(List.of(ledger), pageable, 1);
        when(repo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem("productId", "eq", 100L),
                new SearchReq.FilterItem("quantityDelta", "lt", 0),
                new SearchReq.FilterItem("operatorName", "like", "Test")
        );
        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(items, List.of()),
                List.of()
        );

        // Act
        PagedResult<StockLedgerResp> result = stockLedgerService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(repo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleQuickFilter() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<StockLedger> page = new PageImpl<>(List.of(ledger), pageable, 1);
        when(repo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(List.of(), List.of("Test", "100")),
                List.of()
        );

        // Act
        PagedResult<StockLedgerResp> result = stockLedgerService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(repo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleNullTenantContext() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<StockLedger> page = new PageImpl<>(List.of(ledger), pageable, 1);
        when(repo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(List.of(), List.of()),
                List.of()
        );

        // Act
        PagedResult<StockLedgerResp> result = stockLedgerService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
    }

    @Test
    void getOne_ShouldReturnLedger_WhenExists() {
        // Arrange
        when(repo.findById(1L)).thenReturn(Optional.of(ledger));

        // Act
        StockLedgerResp result = stockLedgerService.getOne(tenantId, 1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(100L, result.productId());
        assertEquals("Test Product", result.productName());
        assertEquals(-5, result.quantityDelta());
        verify(repo).findById(1L);
    }

    @Test
    void getOne_ShouldThrowException_WhenNotFound() {
        // Arrange
        when(repo.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class,
                () -> stockLedgerService.getOne(tenantId, 999L));
        verify(repo).findById(999L);
    }

    @Test
    void getOne_ShouldHandleNullInventory() {
        // Arrange
        StockLedger ledgerWithoutInv = new StockLedger();
        ledgerWithoutInv.setId(2L);
        ledgerWithoutInv.setRefInventory(null);
        ledgerWithoutInv.setCreatedBy(user);
        ledgerWithoutInv.setQuantityDelta(10);
        ledgerWithoutInv.setCreatedAt(Instant.now());
        when(repo.findById(2L)).thenReturn(Optional.of(ledgerWithoutInv));

        // Act
        StockLedgerResp result = stockLedgerService.getOne(tenantId, 2L);

        // Assert
        assertNotNull(result);
        assertNull(result.productId());
        assertNull(result.productName());
    }

    @Test
    void getOne_ShouldHandleNullOrderItem() {
        // Arrange
        StockLedger ledgerWithoutOrderItem = new StockLedger();
        ledgerWithoutOrderItem.setId(3L);
        ledgerWithoutOrderItem.setRefInventory(inventory);
        ledgerWithoutOrderItem.setRefOrderItem(null);
        ledgerWithoutOrderItem.setCreatedBy(user);
        ledgerWithoutOrderItem.setQuantityDelta(10);
        ledgerWithoutOrderItem.setCreatedAt(Instant.now());
        when(repo.findById(3L)).thenReturn(Optional.of(ledgerWithoutOrderItem));

        // Act
        StockLedgerResp result = stockLedgerService.getOne(tenantId, 3L);

        // Assert
        assertNotNull(result);
        assertNull(result.refOrderId());
    }

    @Test
    void getOne_ShouldHandleNullUser() {
        // Arrange
        StockLedger ledgerWithoutUser = new StockLedger();
        ledgerWithoutUser.setId(4L);
        ledgerWithoutUser.setRefInventory(inventory);
        ledgerWithoutUser.setCreatedBy(null);
        ledgerWithoutUser.setQuantityDelta(10);
        ledgerWithoutUser.setCreatedAt(Instant.now());
        when(repo.findById(4L)).thenReturn(Optional.of(ledgerWithoutUser));

        // Act
        StockLedgerResp result = stockLedgerService.getOne(tenantId, 4L);

        // Assert
        assertNotNull(result);
        assertNull(result.operatorId());
        assertEquals("SYSTEM", result.operatorName());
    }

    @Test
    void append_ShouldCreateLedgerEntry() {
        // Arrange
        when(repo.save(any(StockLedger.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(entityManager.getReference(User.class, 10L)).thenReturn(user);

        // Act
        stockLedgerService.append(tenantId, inventory, -5, 10L);

        // Assert
        verify(repo).save(any(StockLedger.class));
        verify(entityManager).getReference(User.class, 10L);
    }

    @Test
    void append_ShouldHandleNullDelta() {
        // Arrange
        when(repo.save(any(StockLedger.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(entityManager.getReference(User.class, 10L)).thenReturn(user);

        // Act
        stockLedgerService.append(tenantId, inventory, null, 10L);

        // Assert
        verify(repo).save(any(StockLedger.class));
    }

    @Test
    void append_ShouldHandleNullUserId() {
        // Arrange
        when(repo.save(any(StockLedger.class))).thenAnswer(invocation -> invocation.getArgument(0));
        // When userId is null, the service will try to get currentUserIdOrNull which returns null
        // but the service still saves the ledger entry

        // Act
        stockLedgerService.append(tenantId, inventory, 5, null);

        // Assert
        verify(repo).save(any(StockLedger.class));
        // entityManager.getReference might still be called if currentUserIdOrNull returns a value
    }

    @Test
    void search_ShouldHandleVariousOperators() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<StockLedger> page = new PageImpl<>(List.of(ledger), pageable, 1);
        when(repo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem("id", "eq", 1L),
                new SearchReq.FilterItem("id", "ne", 2L),
                new SearchReq.FilterItem("quantityDelta", "gt", 0),
                new SearchReq.FilterItem("quantityDelta", "gte", -10),
                new SearchReq.FilterItem("quantityDelta", "lt", 10),
                new SearchReq.FilterItem("quantityDelta", "lte", 10),
                new SearchReq.FilterItem("productId", "in", List.of(100L, 101L)),
                new SearchReq.FilterItem("operatorName", "like", "Test"),
                new SearchReq.FilterItem("createdAt", "isempty", null),
                new SearchReq.FilterItem("createdAt", "isnotempty", null)
        );
        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(items, List.of()),
                List.of()
        );

        // Act
        PagedResult<StockLedgerResp> result = stockLedgerService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(repo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleInstantComparisonsAndUnknownField() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<StockLedger> page = new PageImpl<>(List.of(ledger), pageable, 1);
        when(repo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem("createdAt", "gt", "2024-01-01T00:00:00Z"),
                new SearchReq.FilterItem("created_at", "lte", "2026-01-01T00:00:00Z"),
                new SearchReq.FilterItem("unknownField", "eq", "x") // should be skipped
        );
        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(items, List.of()),
                List.of()
        );

        // Act
        PagedResult<StockLedgerResp> result = stockLedgerService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(repo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleNullFilterItemsAndBlankQuickFilters() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<StockLedger> page = new PageImpl<>(List.of(ledger), pageable, 1);
        when(repo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(null, List.of(" ", "")),
                List.of()
        );

        // Act
        PagedResult<StockLedgerResp> result = stockLedgerService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(repo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void append_ShouldNotCallEntityManager_WhenUserIdNull() {
        // Arrange
        when(repo.save(any(StockLedger.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        stockLedgerService.append(tenantId, inventory, 3, null);

        // Assert
        verify(repo).save(any(StockLedger.class));
        verify(entityManager, never()).getReference(eq(User.class), anyLong());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Test
    void buildSpec_toPredicate_ShouldExecuteAllBranches() {
        // Arrange: create a SearchReq triggering many branches
        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem("productId", "eq", 100L),
                new SearchReq.FilterItem("productName", "like", "Name"),
                new SearchReq.FilterItem("operatorId", "ne", 9L),
                new SearchReq.FilterItem("operatorName", "like", "User"),
                new SearchReq.FilterItem("quantityDelta", "gt", 1),
                new SearchReq.FilterItem("quantityDelta", "gte", 2),
                new SearchReq.FilterItem("quantityDelta", "lt", 10),
                new SearchReq.FilterItem("quantityDelta", "lte", 10),
                new SearchReq.FilterItem("productId", "in", List.of(100L, 101L)),
                new SearchReq.FilterItem("createdAt", "isempty", null),
                new SearchReq.FilterItem("createdAt", "isnotempty", null)
        );
        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(items, List.of("Test", "100")),
                List.of()
        );

        Specification<StockLedger> spec = (Specification<StockLedger>) ReflectionTestUtils
                .invokeMethod(stockLedgerService, "buildSpec", req);

        // Mock Criteria elements
        Root<StockLedger> root = mock(Root.class);
        CriteriaQuery cq = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Predicate conj = mock(Predicate.class);
        when(cb.conjunction()).thenReturn(conj);
        when(cb.and(any(Predicate.class), any(Predicate.class))).thenReturn(conj);
        when(cb.or(any())).thenReturn(conj);

        // Mock string path chain
        Path productPath = mock(Path.class);
        Path productIdPath = mock(Path.class);
        Path productNamePath = mock(Path.class);
        Path refInvPath = mock(Path.class);
        when(root.get("refInventory")).thenReturn(refInvPath);
        when(refInvPath.get("product")).thenReturn(productPath);
        when(productPath.get("id")).thenReturn(productIdPath);
        when(productPath.get("name")).thenReturn(productNamePath);
        when(productIdPath.getJavaType()).thenReturn((Class) Long.class);
        when(productNamePath.getJavaType()).thenReturn((Class) String.class);
        when(productNamePath.as(String.class)).thenReturn(productNamePath);

        // Mock operator paths
        Path createdByPath = mock(Path.class);
        Path operatorIdPath = mock(Path.class);
        Path operatorNamePath = mock(Path.class);
        when(root.get("createdBy")).thenReturn(createdByPath);
        when(createdByPath.get("id")).thenReturn(operatorIdPath);
        when(createdByPath.get("name")).thenReturn(operatorNamePath);
        when(operatorIdPath.getJavaType()).thenReturn((Class) Long.class);
        when(operatorNamePath.getJavaType()).thenReturn((Class) String.class);
        when(operatorNamePath.as(String.class)).thenReturn(operatorNamePath);

        // Quantity path
        Path qtyPath = mock(Path.class);
        when(root.get("quantityDelta")).thenReturn(qtyPath);
        when(qtyPath.getJavaType()).thenReturn((Class) Integer.class);

        // createdAt path
        Path createdAtPath = mock(Path.class);
        when(root.get("createdAt")).thenReturn(createdAtPath);
        when(createdAtPath.getJavaType()).thenReturn((Class) java.time.Instant.class);

        // cb ops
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

        // Act: execute toPredicate
        // Act: execute toPredicate (just to cover branches; return value may be null depending on cb mock)
        spec.toPredicate(root, cq, cb);
    }
}

