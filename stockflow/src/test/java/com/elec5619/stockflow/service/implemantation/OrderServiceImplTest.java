package com.elec5619.stockflow.service.implemantation;

import com.elec5619.stockflow.dto.CreateOrderReq;
import com.elec5619.stockflow.dto.OrderResp;
import com.elec5619.stockflow.dto.PagedResult;
import com.elec5619.stockflow.dto.SearchReq;
import com.elec5619.stockflow.entity.*;
import com.elec5619.stockflow.entity.type.OrderStatus;
import com.elec5619.stockflow.error.*;
import com.elec5619.stockflow.repository.*;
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
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrderServiceImplTest {

    @Mock
    private SalesOrderRepository orderRepo;

    @Mock
    private OrderItemRepository orderItemRepo;

    @Mock
    private OrderStatusHistoryRepository oshRepo;

    @Mock
    private ProductRepository productRepo;

    @Mock
    private InventoryRepository inventoryRepo;

    @Mock
    private StockLedgerRepository ledgerRepo;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Long tenantId;
    private Long userId;
    private SalesOrder order;
    private Product product;
    private OrderItem orderItem;
    private Inventory inventory;

    @BeforeEach
    void setUp() {
        tenantId = 1L;
        userId = 100L;

        product = new Product();
        product.setId(1L);
        product.setName("Test Product");
        product.setPrice(new BigDecimal("99.99"));

        inventory = new Inventory();
        inventory.setId(1L);
        inventory.setProduct(product);
        inventory.setStockAmount(100);

        order = new SalesOrder();
        order.setId(1L);
        order.setStatus(OrderStatus.NOT_STARTED);
        order.setAddress("123 Test Street");
        order.setCreatedAt(Instant.now());
        order.setUpdatedAt(Instant.now());

        orderItem = new OrderItem();
        orderItem.setId(1L);
        orderItem.setOrder(order);
        orderItem.setProduct(product);
        orderItem.setQuantity(5);
        orderItem.setUnitPrice(new BigDecimal("99.99"));

        // Mock security context
        Authentication auth = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(auth);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getPrincipal()).thenReturn(userId);

        when(entityManager.getReference(eq(User.class), anyLong())).thenReturn(mock(User.class));
        ReflectionTestUtils.setField(orderService, "em", entityManager);
    }

    @Test
    void createDraft_ShouldCreateDraftOrder() {
        // Arrange
        CreateOrderReq.Item item = new CreateOrderReq.Item(1L, 5, null);
        CreateOrderReq req = new CreateOrderReq(null, "123 Test Street", List.of(item));
        when(orderRepo.save(any(SalesOrder.class))).thenAnswer(invocation -> {
            SalesOrder o = invocation.getArgument(0);
            o.setId(1L);
            return o;
        });
        when(productRepo.findById(1L)).thenReturn(Optional.of(product));
        when(orderItemRepo.save(any(OrderItem.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(oshRepo.save(any(OrderStatusHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(entityManager.getReference(eq(User.class), eq(userId))).thenReturn(mock(User.class));

        // Act
        OrderResp result = orderService.createDraft(req, userId);

        // Assert
        assertNotNull(result);
        assertEquals(OrderStatus.NOT_STARTED, result.status());
        assertEquals("123 Test Street", result.address());
        assertEquals(1, result.items().size());
        verify(orderRepo).save(any(SalesOrder.class));
        verify(oshRepo).save(any(OrderStatusHistory.class));
    }

    @Test
    void createDraft_ShouldTrimAddress() {
        // Arrange
        CreateOrderReq.Item item = new CreateOrderReq.Item(1L, 1, null);
        CreateOrderReq req = new CreateOrderReq(null, "  789 Trim St  ", List.of(item));
        when(orderRepo.save(any(SalesOrder.class))).thenAnswer(invocation -> {
            SalesOrder o = invocation.getArgument(0);
            o.setId(2L);
            return o;
        });
        when(productRepo.findById(1L)).thenReturn(Optional.of(product));
        when(orderItemRepo.save(any(OrderItem.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(oshRepo.save(any(OrderStatusHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(entityManager.getReference(eq(User.class), eq(userId))).thenReturn(mock(User.class));

        // Act
        OrderResp result = orderService.createDraft(req, userId);

        // Assert
        assertEquals("789 Trim St", result.address());
    }

    @Test
    void createDraft_ShouldThrowException_WhenProductNotFound() {
        // Arrange
        CreateOrderReq.Item item = new CreateOrderReq.Item(999L, 5, null);
        CreateOrderReq req = new CreateOrderReq(null, "123 Test Street", List.of(item));
        when(orderRepo.save(any(SalesOrder.class))).thenAnswer(invocation -> {
            SalesOrder o = invocation.getArgument(0);
            o.setId(1L);
            return o;
        });
        when(productRepo.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> orderService.createDraft(req, userId));
        assertTrue(exception.getMessage().contains("Product"));
    }

    @Test
    void submit_ShouldChangeStatusToInProgress_WhenOrderIsNotStarted() {
        // Arrange
        order.setStatus(OrderStatus.NOT_STARTED);
        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepo.save(any(SalesOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(orderItemRepo.findByOrder_Id(1L)).thenReturn(List.of(orderItem));
        when(oshRepo.save(any(OrderStatusHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(entityManager.getReference(eq(User.class), eq(userId))).thenReturn(mock(User.class));

        // Act
        OrderResp result = orderService.submit(1L, userId);

        // Assert
        assertNotNull(result);
        assertEquals(OrderStatus.IN_PROGRESS, result.status());
        verify(orderRepo, atLeastOnce()).save(argThat(o -> o.getStatus() == OrderStatus.IN_PROGRESS));
        verify(oshRepo).save(any(OrderStatusHistory.class));
    }

    @Test
    void submit_ShouldThrowException_WhenOrderIsNotInNotStartedState() {
        // Arrange
        order.setStatus(OrderStatus.IN_PROGRESS);
        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));

        // Act & Assert
        OrderStateException exception = assertThrows(OrderStateException.class,
                () -> orderService.submit(1L, userId));
        assertTrue(exception.getMessage().contains("NOT_STARTED"));
        verify(orderRepo, never()).save(any(SalesOrder.class));
    }

    @Test
    void complete_ShouldCompleteOrder_WhenOrderIsInProgress() {
        // Arrange
        order.setStatus(OrderStatus.IN_PROGRESS);
        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
        when(orderItemRepo.findByOrder_Id(1L)).thenReturn(List.of(orderItem));
        when(ledgerRepo.existsByRefOrderItem_Id(1L)).thenReturn(false);
        when(inventoryRepo.findForUpdateByProductId(1L)).thenReturn(Optional.of(inventory));
        when(inventoryRepo.save(any(Inventory.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(ledgerRepo.save(any(StockLedger.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(orderRepo.save(any(SalesOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(oshRepo.save(any(OrderStatusHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(entityManager.getReference(eq(User.class), eq(userId))).thenReturn(mock(User.class));

        // Act
        OrderResp result = orderService.complete(1L, userId);

        // Assert
        assertNotNull(result);
        assertEquals(OrderStatus.COMPLETED, result.status());
        assertEquals(1, result.items().size()); // Ensure items are returned
        verify(inventoryRepo).save(argThat(inv -> inv.getStockAmount() == 95)); // 100 - 5
        verify(ledgerRepo).save(any(StockLedger.class));
        verify(oshRepo).save(any(OrderStatusHistory.class));
    }

    @Test
    void complete_ShouldThrowException_WhenOrderIsNotInProgress() {
        // Arrange
        order.setStatus(OrderStatus.NOT_STARTED);
        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));

        // Act & Assert
        OrderStateException exception = assertThrows(OrderStateException.class,
                () -> orderService.complete(1L, userId));
        assertTrue(exception.getMessage().contains("IN_PROGRESS"));
    }

    @Test
    void complete_ShouldThrowException_WhenInsufficientStock() {
        // Arrange
        order.setStatus(OrderStatus.IN_PROGRESS);
        inventory.setStockAmount(3); // Less than required 5
        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
        when(orderItemRepo.findByOrder_Id(1L)).thenReturn(List.of(orderItem));
        when(ledgerRepo.existsByRefOrderItem_Id(1L)).thenReturn(false);
        when(inventoryRepo.findForUpdateByProductId(1L)).thenReturn(Optional.of(inventory));

        // Act & Assert
        InsufficientStockException exception = assertThrows(InsufficientStockException.class,
                () -> orderService.complete(1L, userId));
        assertTrue(exception.getMessage().contains("Insufficient stock"));
    }

    @Test
    void complete_ShouldSkipItems_WhenLedgerEntryAlreadyExists() {
        // Arrange
        order.setStatus(OrderStatus.IN_PROGRESS);
        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
        when(orderItemRepo.findByOrder_Id(1L)).thenReturn(List.of(orderItem));
        when(ledgerRepo.existsByRefOrderItem_Id(1L)).thenReturn(true); // Already processed
        when(orderRepo.save(any(SalesOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(oshRepo.save(any(OrderStatusHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(entityManager.getReference(eq(User.class), eq(userId))).thenReturn(mock(User.class));

        // Act
        OrderResp result = orderService.complete(1L, userId);

        // Assert
        assertNotNull(result);
        assertEquals(OrderStatus.COMPLETED, result.status());
        verify(inventoryRepo, never()).findForUpdateByProductId(any());
    }

    @Test
    void cancel_ShouldChangeStatusToNotStarted_WhenOrderIsInProgress() {
        // Arrange
        order.setStatus(OrderStatus.IN_PROGRESS);
        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepo.save(any(SalesOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(orderItemRepo.findByOrder_Id(1L)).thenReturn(List.of(orderItem));
        when(oshRepo.save(any(OrderStatusHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));
        User mockUser = mock(User.class);
        when(entityManager.getReference(eq(User.class), eq(userId))).thenReturn(mockUser);

        // Act
        OrderResp result = orderService.cancel(1L, userId);

        // Assert
        assertNotNull(result);
        assertEquals(OrderStatus.NOT_STARTED, result.status());
        verify(orderRepo).save(argThat(o -> o.getStatus() == OrderStatus.NOT_STARTED));
        verify(oshRepo).save(any(OrderStatusHistory.class));
    }

    @Test
    void cancel_ShouldThrowException_WhenOrderIsNotInProgress() {
        // Arrange
        order.setStatus(OrderStatus.NOT_STARTED);
        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));

        // Act & Assert
        OrderStateException exception = assertThrows(OrderStateException.class,
                () -> orderService.cancel(1L, userId));
        assertTrue(exception.getMessage().contains("IN_PROGRESS"));
    }

    @Test
    void update_ShouldUpdateOrder_WhenOrderIsNotStarted() {
        // Arrange
        order.setStatus(OrderStatus.NOT_STARTED);
        CreateOrderReq.Item newItem = new CreateOrderReq.Item(1L, 10, null);
        CreateOrderReq req = new CreateOrderReq(null, "456 New Street", List.of(newItem));

        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepo.save(any(SalesOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));
        doNothing().when(orderItemRepo).deleteByOrder_Id(1L);
        when(productRepo.findById(1L)).thenReturn(Optional.of(product));
        when(orderItemRepo.save(any(OrderItem.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(orderItemRepo.findByOrder_Id(1L)).thenReturn(List.of());

        // Act
        OrderResp result = orderService.update(1L, req, userId);

        // Assert
        assertNotNull(result);
        verify(orderRepo).save(argThat(o -> o.getAddress().equals("456 New Street")));
        verify(orderItemRepo).deleteByOrder_Id(1L);
    }

    @Test
    void update_ShouldThrowException_WhenTryingToEditItemsOnNonNotStartedOrder() {
        // Arrange
        order.setStatus(OrderStatus.IN_PROGRESS);
        CreateOrderReq.Item item = new CreateOrderReq.Item(1L, 10, null);
        CreateOrderReq req = new CreateOrderReq(null, "456 New Street", List.of(item));

        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));

        // Act & Assert
        OrderStateException exception = assertThrows(OrderStateException.class,
                () -> orderService.update(1L, req, userId));
        assertTrue(exception.getMessage().contains("NOT_STARTED"));
    }

    @Test
    void update_ShouldSubmitOrder_WhenStatusChangesFromNotStartedToInProgress() {
        // Arrange
        order.setStatus(OrderStatus.NOT_STARTED);
        CreateOrderReq req = new CreateOrderReq("IN_PROGRESS", "123 Test Street", java.util.List.of());
        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepo.save(any(SalesOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(orderItemRepo.findByOrder_Id(1L)).thenReturn(List.of(orderItem));
        when(oshRepo.save(any(OrderStatusHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));
        User mockUser = mock(User.class);
        when(entityManager.getReference(eq(User.class), eq(userId))).thenReturn(mockUser);

        // Act
        OrderResp result = orderService.update(1L, req, userId);

        // Assert
        assertNotNull(result);
        assertEquals(OrderStatus.IN_PROGRESS, result.status());
    }

    @Test
    void update_ShouldCompleteOrder_WhenStatusChangesFromInProgressToCompleted() {
        // Arrange
        order.setStatus(OrderStatus.IN_PROGRESS);
        CreateOrderReq req = new CreateOrderReq("COMPLETED", "123 Test Street", null);
        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
        when(orderItemRepo.findByOrder_Id(1L)).thenReturn(List.of(orderItem));
        when(ledgerRepo.existsByRefOrderItem_Id(1L)).thenReturn(false);
        when(inventoryRepo.findForUpdateByProductId(1L)).thenReturn(Optional.of(inventory));
        when(inventoryRepo.save(any(Inventory.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(ledgerRepo.save(any(StockLedger.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(orderRepo.save(any(SalesOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(oshRepo.save(any(OrderStatusHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));
        User mockUser = mock(User.class);
        when(entityManager.getReference(eq(User.class), eq(userId))).thenReturn(mockUser);

        // Act
        OrderResp result = orderService.update(1L, req, userId);

        // Assert
        assertNotNull(result);
        assertEquals(OrderStatus.COMPLETED, result.status());
    }

    @Test
    void update_ShouldThrowException_WhenTransitionIsUnsupported() {
        // Arrange
        order.setStatus(OrderStatus.NOT_STARTED);
        CreateOrderReq req = new CreateOrderReq("COMPLETED", "123 Test Street", java.util.List.of());
        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
        when(orderItemRepo.findByOrder_Id(1L)).thenReturn(List.of(orderItem));

        // Act & Assert
        OrderStateException exception = assertThrows(OrderStateException.class,
                () -> orderService.update(1L, req, userId));
        assertTrue(exception.getMessage().contains("Unsupported transition"));
    }

    @Test
    void delete_ShouldDeleteOrder_WhenOrderIsNotStarted() {
        // Arrange
        order.setStatus(OrderStatus.NOT_STARTED);
        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
        doNothing().when(orderItemRepo).deleteByOrder_Id(1L);
        doNothing().when(orderRepo).delete(order);

        // Act
        orderService.delete(1L, userId);

        // Assert
        verify(orderItemRepo).deleteByOrder_Id(1L);
        verify(orderRepo).delete(order);
    }

    @Test
    void delete_ShouldThrowException_WhenOrderIsNotInNotStartedState() {
        // Arrange
        order.setStatus(OrderStatus.IN_PROGRESS);
        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));

        // Act & Assert
        OrderStateException exception = assertThrows(OrderStateException.class,
                () -> orderService.delete(1L, userId));
        assertTrue(exception.getMessage().contains("NOT_STARTED"));
        verify(orderRepo, never()).delete(any(SalesOrder.class));
    }

    @Test
    void getOne_ShouldReturnOrder_WhenOrderExists() {
        // Arrange
        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
        when(orderItemRepo.findByOrder_Id(1L)).thenReturn(List.of(orderItem));

        // Act
        OrderResp result = orderService.getOne(tenantId, 1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(OrderStatus.NOT_STARTED, result.status());
        verify(orderRepo).findById(1L);
    }

    @Test
    void getOne_ShouldThrowException_WhenOrderNotFound() {
        // Arrange
        when(orderRepo.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> orderService.getOne(tenantId, 1L));
        assertTrue(exception.getMessage().contains("Order"));
    }

    @Test
    void search_ShouldReturnFilteredResults() {
        // Arrange
        SearchReq.FilterItem filterItem = new SearchReq.FilterItem("status", "eq", "NOT_STARTED");
        SearchReq.FilterModel filterModel = new SearchReq.FilterModel(List.of(filterItem), null);
        SearchReq searchReq = new SearchReq(null, filterModel, null);

        Pageable pageable = PageRequest.of(0, 10);
        Page<SalesOrder> page = new PageImpl<>(List.of(order), pageable, 1);
        when(orderRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);
        when(orderItemRepo.findAllByOrderIdInFetchProduct(anyList())).thenReturn(List.of(orderItem));

        // Act
        PagedResult<OrderResp> result = orderService.search(tenantId, searchReq, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.items().size());
        verify(orderRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleNullRequest() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<SalesOrder> page = new PageImpl<>(List.of(order), pageable, 1);
        when(orderRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);
        when(orderItemRepo.findAllByOrderIdInFetchProduct(anyList())).thenReturn(List.of(orderItem));

        // Act
        PagedResult<OrderResp> result = orderService.search(tenantId, null, pageable);

        // Assert
        assertNotNull(result);
        verify(orderRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldIgnoreUnknownFields() {
        // Arrange
        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem("unknown", "eq", "x"),
                new SearchReq.FilterItem(null, "eq", "y")
        );
        SearchReq req = new SearchReq(new SearchReq.PaginationModel(0, 10), new SearchReq.FilterModel(items, null), List.of());
        Pageable pageable = PageRequest.of(0, 10);
        Page<SalesOrder> page = new PageImpl<>(List.of(order), pageable, 1);
        when(orderRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);
        when(orderItemRepo.findAllByOrderIdInFetchProduct(anyList())).thenReturn(List.of(orderItem));

        // Act
        PagedResult<OrderResp> result = orderService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(orderRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleIsEmptyAndNotNullOperators() {
        // Arrange
        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem("address", "is_empty", null),
                new SearchReq.FilterItem("address", "notnull", null)
        );
        SearchReq req = new SearchReq(new SearchReq.PaginationModel(0, 10), new SearchReq.FilterModel(items, null), List.of());
        Pageable pageable = PageRequest.of(0, 10);
        Page<SalesOrder> page = new PageImpl<>(List.of(order), pageable, 1);
        when(orderRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);
        when(orderItemRepo.findAllByOrderIdInFetchProduct(anyList())).thenReturn(List.of(orderItem));

        // Act
        PagedResult<OrderResp> result = orderService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(orderRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleInOperatorWithSingleValue() {
        // Arrange
        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem("id", "in", 1L)
        );
        SearchReq req = new SearchReq(new SearchReq.PaginationModel(0, 10), new SearchReq.FilterModel(items, null), List.of());
        Pageable pageable = PageRequest.of(0, 10);
        Page<SalesOrder> page = new PageImpl<>(List.of(order), pageable, 1);
        when(orderRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);
        when(orderItemRepo.findAllByOrderIdInFetchProduct(anyList())).thenReturn(List.of(orderItem));

        // Act
        PagedResult<OrderResp> result = orderService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(orderRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleUnknownOperator() {
        // Arrange
        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem("address", "xyz", "abc")
        );
        SearchReq req = new SearchReq(new SearchReq.PaginationModel(0, 10), new SearchReq.FilterModel(items, null), List.of());
        Pageable pageable = PageRequest.of(0, 10);
        Page<SalesOrder> page = new PageImpl<>(List.of(order), pageable, 1);
        when(orderRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);
        when(orderItemRepo.findAllByOrderIdInFetchProduct(anyList())).thenReturn(List.of(orderItem));

        // Act
        PagedResult<OrderResp> result = orderService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(orderRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldIgnoreBlankQuickFilterValues() {
        // Arrange
        SearchReq.FilterModel fm = new SearchReq.FilterModel(null, List.of(" ", "\t", "\n"));
        SearchReq req = new SearchReq(new SearchReq.PaginationModel(0, 10), fm, List.of());
        Pageable pageable = PageRequest.of(0, 10);
        Page<SalesOrder> page = new PageImpl<>(List.of(order), pageable, 1);
        when(orderRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);
        when(orderItemRepo.findAllByOrderIdInFetchProduct(anyList())).thenReturn(List.of(orderItem));

        // Act
        PagedResult<OrderResp> result = orderService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(orderRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void submit_ShouldThrowResourceNotFound_WhenOrderMissing() {
        // Arrange
        when(orderRepo.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> orderService.submit(999L, userId));
    }

    @Test
    void submit_ShouldThrowBadCredentials_WhenUserIdNullAndNoAuth() {
        // Arrange
        order.setStatus(OrderStatus.NOT_STARTED);
        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
        SecurityContextHolder.clearContext();

        // Act & Assert
        assertThrows(BadCredentialsException.class, () -> orderService.submit(1L, null));
    }

    @Test
    void search_ShouldHandleVariousOperatorsAndQuickFilters() {
        // Arrange
        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem("id", "eq", "1"),
                new SearchReq.FilterItem("status", "ne", "COMPLETED"),
                new SearchReq.FilterItem("created_at", ">", Instant.now().minusSeconds(3600).toString()),
                new SearchReq.FilterItem("updatedAt", "<=", Instant.now().plusSeconds(3600).toString()),
                new SearchReq.FilterItem("address", "contains", "Test"),
                new SearchReq.FilterItem("address", "startswith", "123"),
                new SearchReq.FilterItem("address", "endswith", "Street"),
                new SearchReq.FilterItem("id", "in", List.of(1L, 2L)),
                new SearchReq.FilterItem("address", "isnull", null),
                new SearchReq.FilterItem("address", "is_not_empty", null)
        );
        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(items, List.of("1", "not_started", "Test")),
                List.of()
        );

        Pageable pageable = PageRequest.of(0, 10);
        Page<SalesOrder> page = new PageImpl<>(List.of(order), pageable, 1);
        when(orderRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);
        when(orderItemRepo.findAllByOrderIdInFetchProduct(anyList())).thenReturn(List.of(orderItem));

        // Act
        PagedResult<OrderResp> result = orderService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(orderRepo).findAll(any(Specification.class), eq(pageable));
        verify(orderItemRepo).findAllByOrderIdInFetchProduct(anyList());
    }

    @Test
    void listAll_ShouldReturnAllOrders() {
        // Arrange
        when(orderRepo.findAll(any(Sort.class))).thenReturn(List.of(order));

        // Act
        List<OrderResp> result = orderService.listAll(tenantId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(orderRepo).findAll(any(Sort.class));
    }

    @Test
    void complete_ShouldThrowException_WhenUserNotAuthenticated() {
        // Arrange
        order.setStatus(OrderStatus.IN_PROGRESS);
        SecurityContextHolder.clearContext();
        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
        when(orderItemRepo.findByOrder_Id(1L)).thenReturn(List.of(orderItem));
        when(ledgerRepo.existsByRefOrderItem_Id(1L)).thenReturn(false);
        when(inventoryRepo.findForUpdateByProductId(1L)).thenReturn(Optional.of(inventory));

        // Act & Assert
        assertThrows(BadCredentialsException.class,
                () -> orderService.complete(1L, null));
    }

    @Test
    void complete_ShouldUseCurrentUserId_WhenParamIsNullAndPrincipalIsString() {
        // Arrange
        order.setStatus(OrderStatus.IN_PROGRESS);
        Authentication auth = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(auth);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getPrincipal()).thenReturn("100");

        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
        when(orderItemRepo.findByOrder_Id(1L)).thenReturn(List.of(orderItem));
        when(ledgerRepo.existsByRefOrderItem_Id(1L)).thenReturn(false);
        when(inventoryRepo.findForUpdateByProductId(1L)).thenReturn(Optional.of(inventory));
        when(inventoryRepo.save(any(Inventory.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(ledgerRepo.save(any(StockLedger.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(orderRepo.save(any(SalesOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(oshRepo.save(any(OrderStatusHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(entityManager.getReference(eq(User.class), eq(100L))).thenReturn(mock(User.class));

        // Act
        OrderResp result = orderService.complete(1L, null);

        // Assert
        assertNotNull(result);
        assertEquals(OrderStatus.COMPLETED, result.status());
    }

    @Test
    void update_ShouldUpdateAddress_WhenStatusIsNotStarted() {
        // Arrange
        order.setStatus(OrderStatus.NOT_STARTED);
        CreateOrderReq req = new CreateOrderReq(null, "Updated Address", java.util.List.of());
        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepo.save(any(SalesOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(orderItemRepo.findByOrder_Id(1L)).thenReturn(List.of(orderItem));

        // Act
        OrderResp result = orderService.update(1L, req, userId);

        // Assert
        assertNotNull(result);
        assertEquals("Updated Address", result.address());
        verify(orderRepo).save(any(SalesOrder.class));
    }

    @Test
    void update_ShouldNotUpdateItems_WhenStatusIsNotNotStarted() {
        // Arrange
        order.setStatus(OrderStatus.IN_PROGRESS);
        CreateOrderReq.Item item = new CreateOrderReq.Item(1L, 5, new java.math.BigDecimal("99.99"));
        CreateOrderReq req = new CreateOrderReq(null, null, java.util.List.of(item));
        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
        when(orderItemRepo.findByOrder_Id(1L)).thenReturn(List.of(orderItem));

        // Act & Assert
        OrderStateException exception = assertThrows(OrderStateException.class,
                () -> orderService.update(1L, req, userId));
        assertTrue(exception.getMessage().contains("NOT_STARTED"));
    }

    @Test
    void update_ShouldThrowException_WhenStatusIsInvalid() {
        // Arrange
        order.setStatus(OrderStatus.NOT_STARTED);
        CreateOrderReq req = new CreateOrderReq("INVALID_STATUS", "123 Test Street", java.util.List.of());
        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
        when(orderItemRepo.findByOrder_Id(1L)).thenReturn(List.of(orderItem));

        // Act & Assert
        ValidationException exception = assertThrows(ValidationException.class,
                () -> orderService.update(1L, req, userId));
        assertTrue(exception.getMessage().contains("Invalid status"));
    }

    @Test
    void update_ShouldNotChangeStatus_WhenStatusIsSame() {
        // Arrange
        order.setStatus(OrderStatus.NOT_STARTED);
        CreateOrderReq req = new CreateOrderReq("NOT_STARTED", "123 Test Street", java.util.List.of());
        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
        when(orderItemRepo.findByOrder_Id(1L)).thenReturn(List.of(orderItem));

        // Act
        OrderResp result = orderService.update(1L, req, userId);

        // Assert
        assertNotNull(result);
        assertEquals(OrderStatus.NOT_STARTED, result.status());
    }

    @Test
    void update_ShouldUpdateItems_WhenStatusIsNotStarted() {
        // Arrange
        order.setStatus(OrderStatus.NOT_STARTED);
        Product newProduct = new Product();
        newProduct.setId(2L);
        newProduct.setName("New Product");
        newProduct.setPrice(new BigDecimal("199.99"));

        CreateOrderReq.Item item = new CreateOrderReq.Item(2L, 10, new java.math.BigDecimal("199.99"));
        CreateOrderReq req = new CreateOrderReq(null, "123 Test Street", java.util.List.of(item));
        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepo.save(any(SalesOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(orderItemRepo.findByOrder_Id(1L)).thenReturn(List.of());
        doNothing().when(orderItemRepo).deleteByOrder_Id(1L);
        when(productRepo.findById(2L)).thenReturn(Optional.of(newProduct));
        when(orderItemRepo.save(any(OrderItem.class))).thenAnswer(invocation -> {
            OrderItem oi = invocation.getArgument(0);
            oi.setId(2L);
            return oi;
        });

        // Act
        OrderResp result = orderService.update(1L, req, userId);

        // Assert
        assertNotNull(result);
        verify(orderItemRepo).deleteByOrder_Id(1L);
        verify(orderItemRepo).save(any(OrderItem.class));
    }

    @Test
    void delete_ShouldThrowException_WhenOrderNotFound() {
        // Arrange
        when(orderRepo.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class,
                () -> orderService.delete(1L, userId));
    }

    @Test
    void listAll_ShouldHandleEmptyList() {
        // Arrange
        when(orderRepo.findAll(any(Sort.class))).thenReturn(List.of());

        // Act
        List<OrderResp> result = orderService.listAll(tenantId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void listAll_ShouldUseOrderItemsFromEntity() {
        // Arrange
        order.getOrderItems().add(orderItem); // Using the entity's orderItems
        when(orderRepo.findAll(any(Sort.class))).thenReturn(List.of(order));

        // Act
        List<OrderResp> result = orderService.listAll(tenantId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).items().size());
    }

    @Test
    void update_ShouldHandleOtherUnsupportedTransitions() {
        // Arrange
        order.setStatus(OrderStatus.COMPLETED);
        CreateOrderReq req = new CreateOrderReq("NOT_STARTED", "123 Test Street", java.util.List.of());
        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
        when(orderItemRepo.findByOrder_Id(1L)).thenReturn(List.of(orderItem));

        // Act & Assert
        OrderStateException exception = assertThrows(OrderStateException.class,
                () -> orderService.update(1L, req, userId));
        assertTrue(exception.getMessage().contains("Unsupported transition"));
    }
}

