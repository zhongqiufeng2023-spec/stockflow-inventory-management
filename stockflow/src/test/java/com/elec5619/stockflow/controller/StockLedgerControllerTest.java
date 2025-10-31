package com.elec5619.stockflow.controller;

import com.elec5619.stockflow.dto.PagedResult;
import com.elec5619.stockflow.dto.SearchReq;
import com.elec5619.stockflow.dto.StockLedgerResp;
import com.elec5619.stockflow.service.StockLedgerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class StockLedgerControllerTest {
    private StockLedgerService service;
    private MockMvc mvc;
    private ObjectMapper om;

    @BeforeEach
    void setup() {
        service = mock(StockLedgerService.class);
        StockLedgerController c = new StockLedgerController(service);
        mvc = MockMvcBuilders.standaloneSetup(c).build();
        om = new ObjectMapper();
    }

    @Test
    void search_ShouldMapSortAndPagination() throws Exception {
        SearchReq req = new SearchReq(new SearchReq.PaginationModel(1, 5), null,
                List.of(new SearchReq.SortItem("created_at", "desc")));
        when(service.search(eq(1L), any(SearchReq.class), any())).thenReturn(new PagedResult<>(List.of(), 0));
        mvc.perform(post("/tenants/1/stock-ledger/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(req)))
                .andExpect(status().isOk());
        verify(service).search(eq(1L), any(SearchReq.class), any());
    }

    @Test
    void getOne_ShouldDelegate() throws Exception {
        when(service.getOne(1L, 9L)).thenReturn(mock(StockLedgerResp.class));
        mvc.perform(get("/tenants/1/stock-ledger/9"))
                .andExpect(status().isOk());
        verify(service).getOne(1L, 9L);
    }
}
