package com.elec5619.stockflow.controller;

import com.elec5619.stockflow.dto.*;
import com.elec5619.stockflow.service.InventoryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class InventoryControllerTest {

    private InventoryService service;
    private MockMvc mvc;
    private ObjectMapper om;

    @BeforeEach
    void setup() {
        service = mock(InventoryService.class);
        InventoryController controller = new InventoryController(service);
        mvc = MockMvcBuilders.standaloneSetup(controller).build();
        om = new ObjectMapper();
    }

    @Test
    void list_ShouldDelegateWithPageParams() throws Exception {
        when(service.list(eq(1L), any(Pageable.class)))
                .thenReturn(new PagedResult<>(List.of(), 0));
        mvc.perform(get("/api/tenants/1/inventories?page=1&pageSize=5"))
                .andExpect(status().isOk());
        verify(service).list(eq(1L), any(Pageable.class));
    }

    @Test
    void list_ShouldClampPageAndPageSize() throws Exception {
        when(service.list(eq(1L), any(Pageable.class)))
                .thenReturn(new PagedResult<>(List.of(), 0));
        mvc.perform(get("/api/tenants/1/inventories?page=-5&pageSize=9999"))
                .andExpect(status().isOk());
        verify(service, atLeastOnce()).list(eq(1L), any(Pageable.class));
    }

    @Test
    void get_ShouldReturnOne() throws Exception {
        InventoryResp resp = new InventoryResp(1L, 9L, "P", 10, 1, 2, null, null);
        when(service.getByProductId(1L, 9L)).thenReturn(resp);
        mvc.perform(get("/api/tenants/1/inventories/9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(9));
    }

    @Test
    void create_ShouldReturn201() throws Exception {
        InventoryReq req = new InventoryReq(9L, 5, 1, 2);
        InventoryResp resp = new InventoryResp(1L, 9L, "P", 5, 1, 2, null, null);
        when(service.create(eq(1L), any(InventoryReq.class))).thenReturn(resp);
        mvc.perform(post("/api/tenants/1/inventories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/tenants/1/inventories/9"));
    }

    @Test
    void adjust_ShouldDelegate_WithNullPrincipal() throws Exception {
        InventoryAdjustReq body = new InventoryAdjustReq(9L, 3, null);
        mvc.perform(post("/api/tenants/1/inventories/adjust")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(body)))
                .andExpect(status().isNoContent());
        verify(service).adjust(1L, 9L, 3, null);
    }

    @Test
    void search_ShouldMapSortField() throws Exception {
        SearchReq req = new SearchReq(new SearchReq.PaginationModel(0, 10), null,
                List.of(new SearchReq.SortItem("stock_amount", "desc")));
        when(service.search(eq(1L), any(SearchReq.class), any(Pageable.class)))
                .thenReturn(new PagedResult<>(List.of(), 0));
        mvc.perform(post("/api/tenants/1/inventories/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(req)))
                .andExpect(status().isOk());
        verify(service).search(eq(1L), any(SearchReq.class), any(Pageable.class));
    }

    @Test
    void search_ShouldMapVariousSortAliases_AndDefaultPageWhenNull() throws Exception {
        // created_at alias
        SearchReq req1 = new SearchReq(new SearchReq.PaginationModel(null, null), null,
                List.of(new SearchReq.SortItem("created_at", "asc")));
        when(service.search(eq(1L), any(SearchReq.class), any(Pageable.class)))
                .thenReturn(new PagedResult<>(List.of(), 0));
        mvc.perform(post("/api/tenants/1/inventories/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(req1)))
                .andExpect(status().isOk());

        // product_id alias
        SearchReq req2 = new SearchReq(new SearchReq.PaginationModel(0, 10), null,
                List.of(new SearchReq.SortItem("product_id", "desc")));
        mvc.perform(post("/api/tenants/1/inventories/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(req2)))
                .andExpect(status().isOk());

        // unknown field falls back to product.id mapping in controller
        SearchReq req3 = new SearchReq(new SearchReq.PaginationModel(0, 10), null,
                List.of(new SearchReq.SortItem("unknown", "desc")));
        mvc.perform(post("/api/tenants/1/inventories/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(req3)))
                .andExpect(status().isOk());
        verify(service, atLeast(3)).search(eq(1L), any(SearchReq.class), any(Pageable.class));
    }

    @Test
    void search_ShouldMapMoreAliases() throws Exception {
        // safety_level
        SearchReq a = new SearchReq(new SearchReq.PaginationModel(0, 10), null,
                List.of(new SearchReq.SortItem("safety_level", "asc")));
        // reorder_point
        SearchReq b = new SearchReq(new SearchReq.PaginationModel(0, 10), null,
                List.of(new SearchReq.SortItem("reorder_point", "desc")));
        // updated_at
        SearchReq c = new SearchReq(new SearchReq.PaginationModel(0, 10), null,
                List.of(new SearchReq.SortItem("updated_at", "asc")));
        when(service.search(eq(1L), any(SearchReq.class), any(Pageable.class)))
                .thenReturn(new PagedResult<>(List.of(), 0));
        mvc.perform(post("/api/tenants/1/inventories/search").contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsString(a)))
                .andExpect(status().isOk());
        mvc.perform(post("/api/tenants/1/inventories/search").contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsString(b)))
                .andExpect(status().isOk());
        mvc.perform(post("/api/tenants/1/inventories/search").contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsString(c)))
                .andExpect(status().isOk());
        verify(service, atLeast(3)).search(eq(1L), any(SearchReq.class), any(Pageable.class));
    }
}


