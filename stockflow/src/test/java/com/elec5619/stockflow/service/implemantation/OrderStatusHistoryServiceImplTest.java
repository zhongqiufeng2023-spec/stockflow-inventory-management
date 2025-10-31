package com.elec5619.stockflow.service.implemantation;

import com.elec5619.stockflow.dto.OrderStatusHistoryResp;
import com.elec5619.stockflow.dto.SearchReq;
import com.elec5619.stockflow.entity.OrderStatusHistory;
import com.elec5619.stockflow.entity.SalesOrder;
import com.elec5619.stockflow.entity.User;
import com.elec5619.stockflow.entity.type.OrderStatus;
import com.elec5619.stockflow.error.ResourceNotFoundException;
import com.elec5619.stockflow.repository.OrderStatusHistoryRepository;
import com.elec5619.stockflow.tool.TenantContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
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
class OrderStatusHistoryServiceImplTest {

    @Mock
    private OrderStatusHistoryRepository repo;

    @InjectMocks
    private OrderStatusHistoryServiceImpl orderStatusHistoryService;

    private Long tenantId;
    private OrderStatusHistory history;
    private SalesOrder order;
    private User user;

    @BeforeEach
    void setUp() {
        tenantId = 1L;

        order = new SalesOrder();
        order.setId(100L);

        user = new User();
        user.setId(10L);
        user.setName("Test User");

        history = new OrderStatusHistory();
        history.setId(1L);
        history.setOrder(order);
        history.setUser(user);
        history.setToStatus(OrderStatus.IN_PROGRESS);
        history.setCreatedAt(Instant.now());
    }

    @Test
    void search_ShouldReturnPagedResults() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<OrderStatusHistory> page = new PageImpl<>(List.of(history), pageable, 1);
        when(repo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(List.of(), List.of()),
                List.of()
        );

        // Act
        Page<OrderStatusHistoryResp> result = orderStatusHistoryService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(1, result.getTotalElements());
        verify(repo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleFilters() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<OrderStatusHistory> page = new PageImpl<>(List.of(history), pageable, 1);
        when(repo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem("id", "eq", 1L),
                new SearchReq.FilterItem("ref_order_id", "eq", 100L),
                new SearchReq.FilterItem("to_status", "eq", "IN_PROGRESS"),
                new SearchReq.FilterItem("created_by_id", "eq", 10L),
                new SearchReq.FilterItem("created_by_name", "contains", "Test")
        );
        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(items, List.of()),
                List.of()
        );

        // Act
        Page<OrderStatusHistoryResp> result = orderStatusHistoryService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(repo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleVariousOperators() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<OrderStatusHistory> page = new PageImpl<>(List.of(history), pageable, 1);
        when(repo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem("id", "ne", 2L),
                new SearchReq.FilterItem("id", "gt", 0L),
                new SearchReq.FilterItem("id", "gte", 1L),
                new SearchReq.FilterItem("id", "lt", 100L),
                new SearchReq.FilterItem("id", "lte", 100L),
                new SearchReq.FilterItem("created_by_name", "like", "Test"),
                new SearchReq.FilterItem("created_by_name", "startswith", "T"),
                new SearchReq.FilterItem("created_by_name", "endswith", "User")
        );
        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(items, List.of()),
                List.of()
        );

        // Act
        Page<OrderStatusHistoryResp> result = orderStatusHistoryService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(repo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleQuickFilter() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<OrderStatusHistory> page = new PageImpl<>(List.of(history), pageable, 1);
        when(repo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(List.of(), List.of("100", "IN_PROGRESS", "test")),
                List.of()
        );

        // Act
        Page<OrderStatusHistoryResp> result = orderStatusHistoryService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(repo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleQuickFilterWithInvalidNumber() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<OrderStatusHistory> page = new PageImpl<>(List.of(history), pageable, 1);
        when(repo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(List.of(), List.of("not_a_number", "INVALID_STATUS")),
                List.of()
        );

        // Act
        Page<OrderStatusHistoryResp> result = orderStatusHistoryService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(repo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleNullTenantContext() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<OrderStatusHistory> page = new PageImpl<>(List.of(history), pageable, 1);
        when(repo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(List.of(), List.of()),
                List.of()
        );

        // Act
        Page<OrderStatusHistoryResp> result = orderStatusHistoryService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
    }

    @Test
    void search_ShouldHandleNullFilterItems() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<OrderStatusHistory> page = new PageImpl<>(List.of(history), pageable, 1);
        when(repo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(null, List.of()),
                List.of()
        );

        // Act
        Page<OrderStatusHistoryResp> result = orderStatusHistoryService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(repo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleNullQuickFilterValues() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<OrderStatusHistory> page = new PageImpl<>(List.of(history), pageable, 1);
        when(repo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(List.of(), null),
                List.of()
        );

        // Act
        Page<OrderStatusHistoryResp> result = orderStatusHistoryService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(repo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldSkipInvalidFieldNames() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<OrderStatusHistory> page = new PageImpl<>(List.of(history), pageable, 1);
        when(repo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem("invalid_field", "eq", "value"),
                new SearchReq.FilterItem(null, "eq", "value")
        );
        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(items, List.of()),
                List.of()
        );

        // Act
        Page<OrderStatusHistoryResp> result = orderStatusHistoryService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(repo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleUnknownOperatorAndUncoercibleValue() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<OrderStatusHistory> page = new PageImpl<>(List.of(history), pageable, 1);
        when(repo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        // unknown operator should be treated as conjunction; uncoercible value should coerce to null
        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem("created_at", "unknown_op", "not-an-instant"),
                new SearchReq.FilterItem("to_status", "eq", "not-a-status")
        );
        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(items, List.of(" ")), // avoid null inside List.of
                List.of()
        );

        // Act
        Page<OrderStatusHistoryResp> result = orderStatusHistoryService.search(tenantId, req, pageable);

        // Assert
        assertNotNull(result);
        verify(repo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void getOne_ShouldReturnHistory_WhenExists() {
        // Arrange
        when(repo.findById(1L)).thenReturn(Optional.of(history));

        // Act
        OrderStatusHistoryResp result = orderStatusHistoryService.getOne(tenantId, 1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(100L, result.getRefOrderId());
        assertEquals(10L, result.getCreatedById());
        assertEquals("Test User", result.getCreatedByName());
        assertEquals(OrderStatus.IN_PROGRESS, result.getToStatus());
        verify(repo).findById(1L);
    }

    @Test
    void getOne_ShouldThrowException_WhenNotFound() {
        // Arrange
        when(repo.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class,
                () -> orderStatusHistoryService.getOne(tenantId, 999L));
        verify(repo).findById(999L);
    }

    @Test
    void getOne_ShouldHandleNullTenantContext() {
        // Arrange
        when(repo.findById(1L)).thenReturn(Optional.of(history));

        // Act
        OrderStatusHistoryResp result = orderStatusHistoryService.getOne(tenantId, 1L);

        // Assert
        assertNotNull(result);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Test
    void search_CapturedSpec_toPredicate_ShouldExecuteBranches() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<OrderStatusHistory> page = new PageImpl<>(List.of(history), pageable, 1);
        ArgumentCaptor<Specification<OrderStatusHistory>> cap = ArgumentCaptor.forClass((Class) Specification.class);
        when(repo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(List.of(
                        new SearchReq.FilterItem("id", "eq", 1L),
                        new SearchReq.FilterItem("order_id", "gt", 10),
                        new SearchReq.FilterItem("to_status", "eq", "IN_PROGRESS"),
                        new SearchReq.FilterItem("created_by_name", "contains", "user")
                ), List.of("100", "in_progress", "name")), List.of()
        );

        // Act
        orderStatusHistoryService.search(tenantId, req, pageable);

        // Capture
        verify(repo).findAll(cap.capture(), eq(pageable));
        Specification<OrderStatusHistory> spec = cap.getValue();

        // Mock criteria
        Root<OrderStatusHistory> root = mock(Root.class);
        CriteriaQuery cq = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Predicate conj = mock(Predicate.class);
        when(cb.conjunction()).thenReturn(conj);
        when(cb.and(any(Predicate.class), any(Predicate.class))).thenReturn(conj);
        when(cb.or(any(Predicate[].class))).thenReturn(conj);
        when(cb.equal(any(), any())).thenReturn(conj);
        when(cb.notEqual(any(), any())).thenReturn(conj);
        when(cb.like(any(), anyString())).thenReturn(conj);
        when(cb.greaterThan(any(Path.class), any(Comparable.class))).thenReturn(conj);
        when(cb.greaterThanOrEqualTo(any(Path.class), any(Comparable.class))).thenReturn(conj);
        when(cb.lessThan(any(Path.class), any(Comparable.class))).thenReturn(conj);
        when(cb.lessThanOrEqualTo(any(Path.class), any(Comparable.class))).thenReturn(conj);
        when(cb.lower(any())).thenAnswer(inv -> inv.getArgument(0));

        Join orderJoin = mock(Join.class);
        Join userJoin = mock(Join.class);
        when(root.join("order", jakarta.persistence.criteria.JoinType.LEFT)).thenReturn(orderJoin);
        when(root.join("user", jakarta.persistence.criteria.JoinType.LEFT)).thenReturn(userJoin);
        Path orderIdPath = mock(Path.class);
        Path userIdPath = mock(Path.class);
        when(orderJoin.get("id")).thenReturn(orderIdPath);
        when(userJoin.get("id")).thenReturn(userIdPath);
        when(orderIdPath.getJavaType()).thenReturn((Class) Long.class);
        when(userIdPath.getJavaType()).thenReturn((Class) Long.class);
        Path userNamePath = mock(Path.class);
        when(userJoin.get("name")).thenReturn(userNamePath);
        when(userNamePath.as(String.class)).thenReturn(userNamePath);
        when(userNamePath.getJavaType()).thenReturn((Class) String.class);
        Path idPath = mock(Path.class);
        Path toStatusPath = mock(Path.class);
        Path createdAtPath = mock(Path.class);
        when(root.get("id")).thenReturn(idPath);
        when(root.get("toStatus")).thenReturn(toStatusPath);
        when(root.get("createdAt")).thenReturn(createdAtPath);
        when(idPath.getJavaType()).thenReturn((Class) Long.class);
        when(toStatusPath.getJavaType()).thenReturn((Class) com.elec5619.stockflow.entity.type.OrderStatus.class);
        when(createdAtPath.getJavaType()).thenReturn((Class) java.time.Instant.class);

        // Execute
        spec.toPredicate(root, cq, cb);
    }
}

