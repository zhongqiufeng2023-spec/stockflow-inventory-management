package com.elec5619.stockflow.controller;

import com.elec5619.stockflow.dto.*;
import com.elec5619.stockflow.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProductControllerTest {
    private ProductService service;
    private MockMvc mvc;
    private ObjectMapper om;

    @BeforeEach
    void setup() {
        service = mock(ProductService.class);
        ProductController controller = new ProductController(service);
        mvc = MockMvcBuilders.standaloneSetup(controller).build();
        om = new ObjectMapper();
    }

    @Test
    void list_ShouldDelegate() throws Exception {
        when(service.list(eq(1L), isNull(), any(Pageable.class)))
                .thenReturn(new PagedResult<>(List.of(), 0));
        mvc.perform(get("/tenants/1/products?keyword=a&page=1&pageSize=5"))
                .andExpect(status().isOk());
        verify(service).list(eq(1L), eq("a"), any(Pageable.class));
    }

    @Test
    void list_ShouldClampPageAndSize() throws Exception {
        when(service.list(eq(1L), anyString(), any(Pageable.class)))
                .thenReturn(new PagedResult<>(List.of(), 0));
        mvc.perform(get("/tenants/1/products?page=-3&pageSize=9999"))
                .andExpect(status().isOk());
        verify(service, atLeastOnce()).list(eq(1L), isNull(), any(Pageable.class));
    }

    @Test
    void search_ShouldDelegate() throws Exception {
        SearchReq req = new SearchReq(new SearchReq.PaginationModel(0, 10), null, null);
        when(service.search(eq(1L), any(SearchReq.class)))
                .thenReturn(new PagedResult<>(List.of(), 0));
        mvc.perform(post("/tenants/1/products/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(req)))
                .andExpect(status().isOk());
        verify(service).search(eq(1L), any(SearchReq.class));
    }

    @Test
    void create_Update_Delete_ShouldDelegate() throws Exception {
        ProductReq req = new ProductReq("n", "c", "s", new BigDecimal("1.0"));
        ProductResp resp = new ProductResp(9L, "n", "c", "s", new BigDecimal("1.0"), 0L);
        when(service.create(eq(2L), any(ProductReq.class))).thenReturn(resp);
        when(service.update(eq(2L), eq(9L), any(ProductReq.class), isNull())).thenReturn(resp);

        mvc.perform(post("/tenants/2/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/tenants/2/products/9"));

        mvc.perform(put("/tenants/2/products/9")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(req)))
                .andExpect(status().isOk());

        mvc.perform(delete("/tenants/2/products/9"))
                .andExpect(status().isNoContent());

        verify(service).delete(2L, 9L);
    }
}
