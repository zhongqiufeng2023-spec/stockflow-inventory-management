package com.elec5619.stockflow.controller;

import com.elec5619.stockflow.dto.*;
import com.elec5619.stockflow.service.DashboardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class DashboardControllerTest {
    private DashboardService service;
    private MockMvc mvc;

    @BeforeEach
    void setup() {
        service = mock(DashboardService.class);
        DashboardController c = new DashboardController(service);
        mvc = MockMvcBuilders.standaloneSetup(c).build();
    }

    @Test
    void endpoints_ShouldDelegate() throws Exception {
        when(service.getMonthlyOrdersSeries(any(DateReq.class))).thenReturn(new OrderSeriesResp(java.util.List.of(), java.util.Map.of()));
        when(service.getOrderValueSeries(any(DateReq.class))).thenReturn(new OrderValueSeriesResp(java.util.List.of(), java.util.Map.of()));
        when(service.getStockStatus()).thenReturn(new StockStatusResp(java.util.List.of(), java.util.Map.of()));

        mvc.perform(post("/tenants/1/dashboard/date").contentType(MediaType.APPLICATION_JSON).content("{\"year\":2024,\"month\":10}"))
                .andExpect(status().isNoContent());
        mvc.perform(post("/tenants/1/dashboard/orders-series").contentType(MediaType.APPLICATION_JSON).content("{\"year\":2024,\"month\":10}"))
                .andExpect(status().isOk());
        mvc.perform(post("/tenants/1/dashboard/order-values").contentType(MediaType.APPLICATION_JSON).content("{\"year\":2024,\"month\":10}"))
                .andExpect(status().isOk());
        mvc.perform(get("/tenants/1/dashboard/stock-status"))
                .andExpect(status().isOk());
    }
}


