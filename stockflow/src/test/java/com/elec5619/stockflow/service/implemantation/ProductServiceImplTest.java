package com.elec5619.stockflow.service.implemantation;

import com.elec5619.stockflow.dto.PagedResult;
import com.elec5619.stockflow.dto.ProductReq;
import com.elec5619.stockflow.dto.ProductResp;
import com.elec5619.stockflow.dto.SearchReq;
import com.elec5619.stockflow.entity.Inventory;
import com.elec5619.stockflow.entity.Product;
import com.elec5619.stockflow.repository.InventoryRepository;
import com.elec5619.stockflow.repository.ProductRepository;
import com.elec5619.stockflow.tool.TenantContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepo;

    @Mock
    private InventoryRepository inventoryRepo;

    @InjectMocks
    private ProductServiceImpl productService;

    private Long tenantId;
    private Product product;
    private ProductReq productReq;

    @BeforeEach
    void setUp() {
        tenantId = 1L;
        product = new Product();
        product.setId(1L);
        product.setName("Test Product");
        product.setCategory("Category1");
        product.setSupplier("Supplier1");
        product.setPrice(new BigDecimal("99.99"));
        product.setVersion(1L);

        productReq = new ProductReq("Test Product", "Category1", "Supplier1", new BigDecimal("99.99"));
    }

    @Test
    void create_ShouldCreateProductAndInventory_WhenProductDoesNotExist() {
        // Arrange
        when(productRepo.save(any(Product.class))).thenAnswer(invocation -> {
            Product p = invocation.getArgument(0);
            p.setId(1L);
            p.setVersion(1L);
            return p;
        });
        when(inventoryRepo.findByProductId(1L)).thenReturn(Optional.empty());
        when(inventoryRepo.save(any(Inventory.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ProductResp result = productService.create(tenantId, productReq);

        // Assert
        assertNotNull(result);
        assertEquals("Test Product", result.name());
        assertEquals("Category1", result.category());
        assertEquals("Supplier1", result.supplier());
        assertEquals(new BigDecimal("99.99"), result.price());

        verify(productRepo).save(any(Product.class));
        verify(inventoryRepo).findByProductId(1L);
        verify(inventoryRepo).save(any(Inventory.class));
        assertNull(TenantContext.get()); // Context should be cleared
    }

    @Test
    void create_ShouldNotCreateInventory_WhenInventoryAlreadyExists() {
        // Arrange
        Inventory existingInventory = new Inventory();
        existingInventory.setId(1L);
        existingInventory.setProduct(product);

        when(productRepo.save(any(Product.class))).thenAnswer(invocation -> {
            Product p = invocation.getArgument(0);
            p.setId(1L);
            return p;
        });
        when(inventoryRepo.findByProductId(1L)).thenReturn(Optional.of(existingInventory));

        // Act
        ProductResp result = productService.create(tenantId, productReq);

        // Assert
        assertNotNull(result);
        verify(productRepo).save(any(Product.class));
        verify(inventoryRepo).findByProductId(1L);
        verify(inventoryRepo, never()).save(any(Inventory.class));
    }

    @Test
    void get_ShouldReturnProduct_WhenProductExists() {
        // Arrange
        when(productRepo.findById(1L)).thenReturn(Optional.of(product));

        // Act
        ProductResp result = productService.get(tenantId, 1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Test Product", result.name());
        verify(productRepo).findById(1L);
    }

    @Test
    void get_ShouldThrowException_WhenProductNotFound() {
        // Arrange
        when(productRepo.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> productService.get(tenantId, 1L));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(productRepo).findById(1L);
    }

    @Test
    void update_ShouldUpdateProduct_WhenProductExistsAndVersionMatches() {
        // Arrange
        ProductReq updateReq = new ProductReq("Updated Product", "Category2", "Supplier2", new BigDecimal("149.99"));
        when(productRepo.findById(1L)).thenReturn(Optional.of(product));
        when(productRepo.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ProductResp result = productService.update(tenantId, 1L, updateReq, 1L);

        // Assert
        assertNotNull(result);
        assertEquals("Updated Product", result.name());
        assertEquals("Category2", result.category());
        assertEquals("Supplier2", result.supplier());
        assertEquals(new BigDecimal("149.99"), result.price());
        verify(productRepo).save(any(Product.class));
    }

    @Test
    void update_ShouldThrowException_WhenProductNotFound() {
        // Arrange
        when(productRepo.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> productService.update(tenantId, 1L, productReq, 1L));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void update_ShouldThrowException_WhenVersionConflict() {
        // Arrange
        when(productRepo.findById(1L)).thenReturn(Optional.of(product));

        // Act & Assert
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> productService.update(tenantId, 1L, productReq, 2L));
        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("Version conflict", exception.getReason());
        verify(productRepo, never()).save(any(Product.class));
    }

    @Test
    void update_ShouldUpdateProduct_WhenVersionIsNull() {
        // Arrange
        when(productRepo.findById(1L)).thenReturn(Optional.of(product));
        when(productRepo.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ProductResp result = productService.update(tenantId, 1L, productReq, null);

        // Assert
        assertNotNull(result);
        verify(productRepo).save(any(Product.class));
    }

    @Test
    void delete_ShouldDeleteProduct_WhenProductExists() {
        // Arrange
        when(productRepo.findById(1L)).thenReturn(Optional.of(product));
        doNothing().when(productRepo).delete(product);

        // Act
        productService.delete(tenantId, 1L);

        // Assert
        verify(productRepo).delete(product);
    }

    @Test
    void delete_ShouldThrowException_WhenProductNotFound() {
        // Arrange
        when(productRepo.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> productService.delete(tenantId, 1L));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(productRepo, never()).delete(any(Product.class));
    }

    @Test
    void delete_ShouldThrowException_WhenProductIsReferenced() {
        // Arrange
        when(productRepo.findById(1L)).thenReturn(Optional.of(product));
        doThrow(new DataIntegrityViolationException("Constraint violation")).when(productRepo).delete(product);

        // Act & Assert
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> productService.delete(tenantId, 1L));
        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("Product is referenced by other records", exception.getReason());
    }

    @Test
    void list_ShouldReturnPagedResults_WhenKeywordProvided() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepo.findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCase("test", "test", pageable))
                .thenReturn(page);

        // Act
        PagedResult<ProductResp> result = productService.list(tenantId, "test", pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.items().size());
        assertEquals(1L, result.itemCount());
        verify(productRepo).findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCase("test", "test", pageable);
    }

    @Test
    void list_ShouldReturnAllProducts_WhenKeywordIsEmpty() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepo.findAll(pageable)).thenReturn(page);

        // Act
        PagedResult<ProductResp> result = productService.list(tenantId, "", pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.items().size());
        verify(productRepo).findAll(pageable);
        verify(productRepo, never()).findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCase(any(), any(), any());
    }

    @Test
    void list_ShouldReturnAllProducts_WhenKeywordIsNull() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepo.findAll(pageable)).thenReturn(page);

        // Act
        PagedResult<ProductResp> result = productService.list(tenantId, null, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.items().size());
        verify(productRepo).findAll(pageable);
    }

    @Test
    void listAll_ShouldReturnAllProducts() {
        // Arrange
        when(productRepo.findAll()).thenReturn(List.of(product));

        // Act
        List<ProductResp> result = productService.listAll(tenantId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(productRepo).findAll();
    }

    @Test
    void search_ShouldReturnFilteredResults_WithFilterModel() {
        // Arrange
        SearchReq.FilterItem filterItem = new SearchReq.FilterItem("name", "eq", "Test Product");
        SearchReq.FilterModel filterModel = new SearchReq.FilterModel(List.of(filterItem), null);
        SearchReq searchReq = new SearchReq(null, filterModel, null);

        Pageable pageable = PageRequest.of(0, 20);
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        // Act
        PagedResult<ProductResp> result = productService.search(tenantId, searchReq);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.items().size());
        verify(productRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldReturnResults_WithPagination() {
        // Arrange
        SearchReq.PaginationModel pagination = new SearchReq.PaginationModel(0, 10);
        SearchReq searchReq = new SearchReq(pagination, null, null);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        // Act
        PagedResult<ProductResp> result = productService.search(tenantId, searchReq);

        // Assert
        assertNotNull(result);
        verify(productRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleNullRequest() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 20);
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        // Act
        PagedResult<ProductResp> result = productService.search(tenantId, null);

        // Assert
        assertNotNull(result);
        verify(productRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldLimitPageSize_WhenSizeExceedsMax() {
        // Arrange
        SearchReq.PaginationModel pagination = new SearchReq.PaginationModel(0, 300);
        SearchReq searchReq = new SearchReq(pagination, null, null);

        Pageable pageable = PageRequest.of(0, 200); // Should be capped at 200
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        // Act
        PagedResult<ProductResp> result = productService.search(tenantId, searchReq);

        // Assert
        assertNotNull(result);
        verify(productRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldApplyQuickFilter() {
        // Arrange
        SearchReq.FilterModel filterModel = new SearchReq.FilterModel(null, List.of("test"));
        SearchReq searchReq = new SearchReq(null, filterModel, null);

        Pageable pageable = PageRequest.of(0, 20);
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        // Act
        PagedResult<ProductResp> result = productService.search(tenantId, searchReq);

        // Assert
        assertNotNull(result);
        verify(productRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void create_ShouldTrimProductFields() {
        // Arrange
        ProductReq reqWithSpaces = new ProductReq("  Test Product  ", "  Category1  ", "  Supplier1  ", new BigDecimal("99.99"));
        ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);
        when(productRepo.save(any(Product.class))).thenAnswer(invocation -> {
            Product p = invocation.getArgument(0);
            p.setId(1L);
            p.setVersion(1L);
            return p;
        });
        when(inventoryRepo.findByProductId(1L)).thenReturn(Optional.empty());
        when(inventoryRepo.save(any(Inventory.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ProductResp result = productService.create(tenantId, reqWithSpaces);

        // Assert
        verify(productRepo).save(productCaptor.capture());
        Product savedProduct = productCaptor.getValue();
        assertEquals("Test Product", savedProduct.getName());
        assertEquals("Category1", savedProduct.getCategory());
        assertEquals("Supplier1", savedProduct.getSupplier());
    }

    @Test
    void search_ShouldHandleMinPageSize() {
        // Arrange
        SearchReq.PaginationModel pagination = new SearchReq.PaginationModel(0, 0);
        SearchReq searchReq = new SearchReq(pagination, null, null);

        Pageable pageable = PageRequest.of(0, 1); // Should be at least 1
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        // Act
        PagedResult<ProductResp> result = productService.search(tenantId, searchReq);

        // Assert
        assertNotNull(result);
        verify(productRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleNegativePage() {
        // Arrange
        SearchReq.PaginationModel pagination = new SearchReq.PaginationModel(-1, 10);
        SearchReq searchReq = new SearchReq(pagination, null, null);

        Pageable pageable = PageRequest.of(0, 10); // Should be at least 0
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        // Act
        PagedResult<ProductResp> result = productService.search(tenantId, searchReq);

        // Assert
        assertNotNull(result);
        verify(productRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleSortModelWithNullField() {
        // Arrange
        SearchReq.SortItem sortItem1 = new SearchReq.SortItem(null, "asc");
        SearchReq.SortItem sortItem2 = new SearchReq.SortItem("invalid", "desc");
        SearchReq searchReq = new SearchReq(null, null, List.of(sortItem1, sortItem2));

        Pageable pageable = PageRequest.of(0, 20);
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        // Act
        PagedResult<ProductResp> result = productService.search(tenantId, searchReq);

        // Assert
        assertNotNull(result);
        verify(productRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleAllFilterOperators() {
        // Arrange
        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem("name", "eq", "Product"),
                new SearchReq.FilterItem("name", "ne", "Other"),
                new SearchReq.FilterItem("name", "like", "Test"),
                new SearchReq.FilterItem("price", "gt", new BigDecimal("10")),
                new SearchReq.FilterItem("price", "gte", new BigDecimal("99.99")),
                new SearchReq.FilterItem("price", "lt", new BigDecimal("200")),
                new SearchReq.FilterItem("price", "lte", new BigDecimal("99.99")),
                new SearchReq.FilterItem("id", "in", List.of(1L, 2L)),
                new SearchReq.FilterItem("version", "ne", 2L),
                new SearchReq.FilterItem("id", "invalid", "value") // Should be ignored
        );
        SearchReq.FilterModel filterModel = new SearchReq.FilterModel(items, null);
        SearchReq searchReq = new SearchReq(null, filterModel, null);

        Pageable pageable = PageRequest.of(0, 20);
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        // Act
        PagedResult<ProductResp> result = productService.search(tenantId, searchReq);

        // Assert
        assertNotNull(result);
        verify(productRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleQuickFilterWithMultipleTerms() {
        // Arrange
        SearchReq.FilterModel filterModel = new SearchReq.FilterModel(null, List.of("test", "product", "category"));
        SearchReq searchReq = new SearchReq(null, filterModel, null);

        Pageable pageable = PageRequest.of(0, 20);
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        // Act
        PagedResult<ProductResp> result = productService.search(tenantId, searchReq);

        // Assert
        assertNotNull(result);
        verify(productRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleQuickFilterWithBlankTerms() {
        // Arrange
        // Note: quickFilterValues list cannot contain null, but can contain empty/blank strings
        SearchReq.FilterModel filterModel = new SearchReq.FilterModel(null, List.of("test", "", "   "));
        SearchReq searchReq = new SearchReq(null, filterModel, null);

        Pageable pageable = PageRequest.of(0, 20);
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        // Act
        PagedResult<ProductResp> result = productService.search(tenantId, searchReq);

        // Assert
        assertNotNull(result);
        verify(productRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleNullFilterItems() {
        // Arrange
        SearchReq.FilterModel filterModel = new SearchReq.FilterModel(null, null);
        SearchReq searchReq = new SearchReq(null, filterModel, null);

        Pageable pageable = PageRequest.of(0, 20);
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        // Act
        PagedResult<ProductResp> result = productService.search(tenantId, searchReq);

        // Assert
        assertNotNull(result);
        verify(productRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleSortModelWithDescOrder() {
        // Arrange
        SearchReq.SortItem sortItem = new SearchReq.SortItem("name", "DESC");
        SearchReq searchReq = new SearchReq(null, null, List.of(sortItem));

        Pageable pageable = PageRequest.of(0, 20, Sort.by(Sort.Order.desc("name")));
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        // Act
        PagedResult<ProductResp> result = productService.search(tenantId, searchReq);

        // Assert
        assertNotNull(result);
        verify(productRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleMultipleSortItems() {
        // Arrange
        List<SearchReq.SortItem> sortItems = List.of(
                new SearchReq.SortItem("name", "asc"),
                new SearchReq.SortItem("price", "desc"),
                new SearchReq.SortItem("category", "asc")
        );
        SearchReq searchReq = new SearchReq(null, null, sortItems);

        Sort sort = Sort.by(
                Sort.Order.asc("name"),
                Sort.Order.desc("price"),
                Sort.Order.asc("category")
        );
        Pageable pageable = PageRequest.of(0, 20, sort);
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        // Act
        PagedResult<ProductResp> result = productService.search(tenantId, searchReq);

        // Assert
        assertNotNull(result);
        verify(productRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleFilterWithNullOperator() {
        // Arrange
        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem("name", null, "Test")
        );
        SearchReq.FilterModel filterModel = new SearchReq.FilterModel(items, null);
        SearchReq searchReq = new SearchReq(null, filterModel, null);

        Pageable pageable = PageRequest.of(0, 20);
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        // Act
        PagedResult<ProductResp> result = productService.search(tenantId, searchReq);

        // Assert
        assertNotNull(result);
        verify(productRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleFilterWithNullField() {
        // Arrange
        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem(null, "eq", "value")
        );
        SearchReq.FilterModel filterModel = new SearchReq.FilterModel(items, null);
        SearchReq searchReq = new SearchReq(null, filterModel, null);

        Pageable pageable = PageRequest.of(0, 20);
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        // Act
        PagedResult<ProductResp> result = productService.search(tenantId, searchReq);

        // Assert
        assertNotNull(result);
        verify(productRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void search_ShouldHandleInOperatorWithSingleValue() {
        // Arrange
        List<SearchReq.FilterItem> items = List.of(
                new SearchReq.FilterItem("id", "in", 1L) // Single value, not a list
        );
        SearchReq.FilterModel filterModel = new SearchReq.FilterModel(items, null);
        SearchReq searchReq = new SearchReq(null, filterModel, null);

        Pageable pageable = PageRequest.of(0, 20);
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepo.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        // Act
        PagedResult<ProductResp> result = productService.search(tenantId, searchReq);

        // Assert
        assertNotNull(result);
        verify(productRepo).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void list_ShouldHandleNullKeyword() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepo.findAll(pageable)).thenReturn(page);

        // Act
        PagedResult<ProductResp> result = productService.list(tenantId, null, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.items().size());
        verify(productRepo).findAll(pageable);
        verify(productRepo, never()).findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCase(anyString(), anyString(), any());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Test
    void search_SpecToPredicate_ShouldExecuteBranches() {
        // Arrange
        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(0, 10),
                new SearchReq.FilterModel(List.of(
                        new SearchReq.FilterItem("name", "like", "abc"),
                        new SearchReq.FilterItem("category", "like", "cat"),
                        new SearchReq.FilterItem("supplier", "like", "sup"),
                        new SearchReq.FilterItem("id", "gt", 1),
                        new SearchReq.FilterItem("version", "lte", 10),
                        new SearchReq.FilterItem("price", "gte", "12.34"),
                        new SearchReq.FilterItem("id", "in", List.of(1,2,3)),
                        new SearchReq.FilterItem("name", "eq", "X"),
                        new SearchReq.FilterItem("version", "ne", 2)
                ), List.of("quick", "  ")), List.of()
        );

        Pageable pageable = PageRequest.of(0, 10);
        when(productRepo.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(), pageable, 0));

        ArgumentCaptor<Specification<Product>> cap = ArgumentCaptor.forClass((Class) Specification.class);

        // Act
        productService.search(tenantId, req);

        // Capture and execute spec predicate
        verify(productRepo).findAll(cap.capture(), eq(pageable));
        Specification<Product> spec = cap.getValue();

        Root<Product> root = mock(Root.class);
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

        Path idPath = mock(Path.class);
        Path namePath = mock(Path.class);
        Path categoryPath = mock(Path.class);
        Path supplierPath = mock(Path.class);
        Path pricePath = mock(Path.class);
        Path versionPath = mock(Path.class);
        when(root.get("id")).thenReturn(idPath);
        when(root.get("name")).thenReturn(namePath);
        when(root.get("category")).thenReturn(categoryPath);
        when(root.get("supplier")).thenReturn(supplierPath);
        when(root.get("price")).thenReturn(pricePath);
        when(root.get("version")).thenReturn(versionPath);
        when(namePath.as(String.class)).thenReturn(namePath);
        when(categoryPath.as(String.class)).thenReturn(categoryPath);
        when(supplierPath.as(String.class)).thenReturn(supplierPath);

        // Execute
        spec.toPredicate(root, cq, cb);
    }
}

