package com.elec5619.stockflow.controller;

import com.elec5619.stockflow.dto.*;
import com.elec5619.stockflow.entity.type.OrderStatus;
import com.elec5619.stockflow.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.core.MethodParameter;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class OrderControllerTest {

    private OrderService orderService;
    private MockMvc mvc;
    private ObjectMapper om;

    @BeforeEach
    void setUp() {
        orderService = mock(OrderService.class);
        OrderController controller = new OrderController(orderService);
        mvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(new PrincipalResolver())
                .build();
        om = new ObjectMapper();
    }

    static class PrincipalResolver implements HandlerMethodArgumentResolver {
        @Override
        public boolean supportsParameter(MethodParameter parameter) {
            return parameter.hasParameterAnnotation(AuthenticationPrincipal.class)
                    && parameter.getParameterType().equals(Long.class);
        }
        @Override
        public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer, NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
            String v = webRequest.getHeader("X-Principal-Id");
            return v == null ? null : Long.valueOf(v);
        }
    }

    @Test
    void search_ShouldDelegateToService_WithMappedPageable() throws Exception {
        SearchReq req = new SearchReq(
                new SearchReq.PaginationModel(2, 5),
                new SearchReq.FilterModel(null, null),
                List.of(new SearchReq.SortItem("created_at", "desc"))
        );
        OrderResp row = new OrderResp(1L, OrderStatus.NOT_STARTED, "addr", Instant.now(), Instant.now(), List.of());
        when(orderService.search(eq(1L), any(SearchReq.class), any(Pageable.class)))
                .thenReturn(new PagedResult<>(List.of(row), 1));

        mvc.perform(post("/tenants/1/orders/search")
                        .contentType("application/json")
                        .content(om.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value(1));

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(orderService).search(eq(1L), any(SearchReq.class), pageableCaptor.capture());
        Pageable p = pageableCaptor.getValue();
        assertEquals(2, p.getPageNumber());
        assertEquals(5, p.getPageSize());
        assertEquals("createdAt: DESC", p.getSort().toString());
    }

    @Test
    void getOne_ShouldReturnData() throws Exception {
        OrderResp row = new OrderResp(9L, OrderStatus.NOT_STARTED, "a", Instant.now(), Instant.now(), List.of());
        when(orderService.getOne(1L, 9L)).thenReturn(row);

        mvc.perform(get("/tenants/1/orders/9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(9));

        verify(orderService).getOne(1L, 9L);
    }

    @Test
    void create_ShouldRequirePrincipalAndDelegate() throws Exception {
        CreateOrderReq.Item item = new CreateOrderReq.Item(1L, 1, null);
        CreateOrderReq req = new CreateOrderReq(null, "abc", List.of(item));
        OrderResp resp = new OrderResp(3L, OrderStatus.NOT_STARTED, "abc", Instant.now(), Instant.now(), List.of());
        when(orderService.createDraft(any(CreateOrderReq.class), eq(100L))).thenReturn(resp);

        mvc.perform(post("/tenants/2/orders")
                        .contentType("application/json")
                        .header("X-Principal-Id", "100")
                        .content(om.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3));

        verify(orderService).createDraft(any(CreateOrderReq.class), eq(100L));
    }

    @Test
    void update_ShouldDelegateWithPrincipal() throws Exception {
        CreateOrderReq req = new CreateOrderReq(null, "x", List.of());
        OrderResp resp = new OrderResp(5L, OrderStatus.NOT_STARTED, "x", Instant.now(), Instant.now(), List.of());
        when(orderService.update(eq(7L), any(CreateOrderReq.class), eq(200L))).thenReturn(resp);
        mvc.perform(put("/tenants/9/orders/7").header("X-Principal-Id", "200")
                        .contentType("application/json").content(om.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5));
        verify(orderService).update(eq(7L), any(CreateOrderReq.class), eq(200L));
    }

    @Test
    void delete_ShouldDelegateWithPrincipal() throws Exception {
        mvc.perform(delete("/tenants/3/orders/8").header("X-Principal-Id", "300"))
                .andExpect(status().isNoContent());
        verify(orderService).delete(8L, 300L);
    }

    @Test
    void search_ShouldHandleNullPagination_AndInvalidSortItems() throws Exception {
        List<SearchReq.SortItem> sorts = new java.util.ArrayList<>();
        sorts.add(new SearchReq.SortItem(null, "desc"));
        sorts.add(null);
        SearchReq req = new SearchReq(new SearchReq.PaginationModel(null, null), null, sorts);
        when(orderService.search(eq(1L), any(SearchReq.class), any(Pageable.class)))
                .thenReturn(new PagedResult<>(List.of(), 0));
        mvc.perform(post("/tenants/1/orders/search")
                        .contentType("application/json")
                        .content(om.writeValueAsString(req)))
                .andExpect(status().isOk());
        verify(orderService).search(eq(1L), any(SearchReq.class), any(Pageable.class));
    }

    @Test
    void search_ShouldHandleMultipleSortItems() throws Exception {
        List<SearchReq.SortItem> sorts = List.of(
                new SearchReq.SortItem("created_at", "asc"),
                new SearchReq.SortItem("status", "desc"));
        SearchReq req = new SearchReq(new SearchReq.PaginationModel(0, 10), null, sorts);
        when(orderService.search(eq(1L), any(SearchReq.class), any(Pageable.class)))
                .thenReturn(new PagedResult<>(List.of(), 0));
        mvc.perform(post("/tenants/1/orders/search")
                        .contentType("application/json")
                        .content(om.writeValueAsString(req)))
                .andExpect(status().isOk());
        verify(orderService).search(eq(1L), any(SearchReq.class), any(Pageable.class));
    }

    @Test
    void create_Update_Delete_ShouldThrow_WhenPrincipalMissing() throws Exception {
        CreateOrderReq.Item item = new CreateOrderReq.Item(1L, 1, null);
        CreateOrderReq req = new CreateOrderReq(null, "x", List.of(item));

        org.junit.jupiter.api.Assertions.assertThrows(Exception.class, () ->
                mvc.perform(post("/tenants/2/orders").contentType("application/json").content(om.writeValueAsString(req))).andReturn()
        );
        org.junit.jupiter.api.Assertions.assertThrows(Exception.class, () ->
                mvc.perform(put("/tenants/2/orders/7").contentType("application/json").content(om.writeValueAsString(req))).andReturn()
        );
        org.junit.jupiter.api.Assertions.assertThrows(Exception.class, () ->
                mvc.perform(delete("/tenants/2/orders/7")).andReturn()
        );
    }
}


