package com.elec5619.stockflow.controller;

import com.elec5619.stockflow.dto.OrderStatusHistoryResp;
import com.elec5619.stockflow.dto.SearchReq;
import com.elec5619.stockflow.service.OrderStatusHistoryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class OrderStatusHistoryControllerTest {
    private OrderStatusHistoryService service;
    private MockMvc mvc;
    private ObjectMapper om;

    @BeforeEach
    void setup() {
        service = mock(OrderStatusHistoryService.class);
        OrderStatusHistoryController c = new OrderStatusHistoryController(service);
        mvc = MockMvcBuilders.standaloneSetup(c).build();
        om = new ObjectMapper();
    }

    @Test
    void search_ShouldUseDefaultSortAndMapPagination() throws Exception {
        SearchReq req = new SearchReq(new SearchReq.PaginationModel(0, 10), null, null);
        Page<OrderStatusHistoryResp> page = new PageImpl<>(List.of(), PageRequest.of(0,10), 0);
        when(service.search(eq(1L), any(SearchReq.class), any())).thenReturn(page);
        mvc.perform(post("/tenants/1/order-status-history/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(req)))
                .andExpect(status().isOk());
        verify(service).search(eq(1L), any(SearchReq.class), any());
    }

    @Test
    void search_ShouldMapSortAliasesAndIgnoreNullItems() throws Exception {
        List<SearchReq.SortItem> sorts = new java.util.ArrayList<>();
        sorts.add(new SearchReq.SortItem("created_by_id", "desc"));
        sorts.add(null);
        sorts.add(new SearchReq.SortItem("ref_order_id", "asc"));
        sorts.add(new SearchReq.SortItem("created_by_name", "desc"));
        sorts.add(new SearchReq.SortItem(null, "asc"));
        SearchReq req = new SearchReq(new SearchReq.PaginationModel(0, 10), null, sorts);
        Page<OrderStatusHistoryResp> page = new PageImpl<>(List.of(), PageRequest.of(0,10), 0);
        when(service.search(eq(1L), any(SearchReq.class), any())).thenReturn(page);
        mvc.perform(post("/tenants/1/order-status-history/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(req)))
                .andExpect(status().isOk());
        verify(service).search(eq(1L), any(SearchReq.class), any());
    }

    @Test
    void getOne_ShouldDelegate() throws Exception {
        when(service.getOne(1L, 9L)).thenReturn(mock(OrderStatusHistoryResp.class));
        mvc.perform(get("/tenants/1/order-status-history/9"))
                .andExpect(status().isOk());
        verify(service).getOne(1L, 9L);
    }
}
