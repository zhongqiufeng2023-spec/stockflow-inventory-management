package com.elec5619.stockflow.service.implemantation;

import com.elec5619.stockflow.dto.PagedResult;
import com.elec5619.stockflow.dto.SearchReq;
import com.elec5619.stockflow.dto.OrderResp;
import com.elec5619.stockflow.entity.SalesOrder;
import com.elec5619.stockflow.entity.type.OrderStatus;
import com.elec5619.stockflow.repository.*;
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

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrderServiceImplSearchTest {

	@Mock private SalesOrderRepository orderRepo;
	@Mock private OrderItemRepository orderItemRepo;
	@Mock private OrderStatusHistoryRepository oshRepo;
	@Mock private ProductRepository productRepo;
	@Mock private InventoryRepository inventoryRepo;
	@Mock private StockLedgerRepository ledgerRepo;
	@InjectMocks private OrderServiceImpl orderService;

	private Long tenantId;
	private SalesOrder order;

	@BeforeEach
	void setup() {
		tenantId = 1L;
		order = new SalesOrder();
		order.setId(77L);
		order.setStatus(OrderStatus.NOT_STARTED);
		order.setAddress("Sydney NSW");
		order.setCreatedAt(Instant.now());
		order.setUpdatedAt(Instant.now());
	}

	@Test
	void search_shouldCover_filters_and_quickFilters() {
		Pageable pageable = PageRequest.of(0, 10);
		Page<SalesOrder> page = new PageImpl<>(List.of(order), pageable, 1);
		when(orderRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);
		when(orderItemRepo.findAllByOrderIdInFetchProduct(anyList())).thenReturn(List.of());

		List<SearchReq.FilterItem> items = List.of(
				new SearchReq.FilterItem("id", "eq", 77),
				new SearchReq.FilterItem("status", "in", List.of("NOT_STARTED", "IN_PROGRESS")),
				new SearchReq.FilterItem("address", "contains", "Sydney")
		);
		SearchReq req = new SearchReq(
				new SearchReq.PaginationModel(0, 10),
				new SearchReq.FilterModel(items, List.of("NOT_STARTED", "77", "sydney")),
				List.of(new SearchReq.SortItem("createdAt", "desc"))
		);

		PagedResult<OrderResp> result = orderService.search(tenantId, req, pageable);
		assertNotNull(result);
		assertEquals(1, result.items().size());
		verify(orderRepo).findAll(any(Specification.class), eq(pageable));
	}
}

