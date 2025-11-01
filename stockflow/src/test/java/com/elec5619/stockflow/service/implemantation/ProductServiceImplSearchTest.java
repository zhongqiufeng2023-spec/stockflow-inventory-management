package com.elec5619.stockflow.service.implemantation;

import com.elec5619.stockflow.dto.PagedResult;
import com.elec5619.stockflow.dto.ProductResp;
import com.elec5619.stockflow.dto.SearchReq;
import com.elec5619.stockflow.entity.Product;
import com.elec5619.stockflow.repository.InventoryRepository;
import com.elec5619.stockflow.repository.ProductRepository;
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

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ProductServiceImplSearchTest {

	@Mock private ProductRepository productRepo;
	@Mock private InventoryRepository inventoryRepo;
	@InjectMocks private ProductServiceImpl productService;

	private Long tenantId;
	private Product product;

	@BeforeEach
	void setup() {
		tenantId = 1L;
		product = new Product();
		product.setId(10L);
		product.setName("Alpha");
		product.setCategory("Cat");
		product.setSupplier("Sup");
		product.setPrice(new BigDecimal("12.34"));
	}

	@Test
	void search_shouldCover_operators_and_sort_and_quickFilter() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepo.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

		List<SearchReq.FilterItem> items = List.of(
				new SearchReq.FilterItem("name", "like", "Al"),
				new SearchReq.FilterItem("category", "like", "Cat"),
				new SearchReq.FilterItem("supplier", "like", "Sup"),
				new SearchReq.FilterItem("price", "gt", new BigDecimal("1")),
				new SearchReq.FilterItem("price", "gte", new BigDecimal("12.34")),
				new SearchReq.FilterItem("price", "lt", new BigDecimal("100")),
				new SearchReq.FilterItem("price", "lte", new BigDecimal("12.34")),
                new SearchReq.FilterItem("id", "in", List.of(10L, 11L)),
				new SearchReq.FilterItem("version", "ne", 2)
		);
		SearchReq req = new SearchReq(
				new SearchReq.PaginationModel(0, 20),
				new SearchReq.FilterModel(items, List.of("alp", "cat")),
				List.of(new SearchReq.SortItem("name", "asc"), new SearchReq.SortItem("price", "desc"))
		);

		PagedResult<ProductResp> result = productService.search(tenantId, req);
		assertNotNull(result);
		assertEquals(1, result.items().size());
        verify(productRepo).findAll(any(Specification.class), any(Pageable.class));
	}
}
