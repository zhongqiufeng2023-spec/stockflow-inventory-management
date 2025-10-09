package com.elec5619.stockflow.service;

import com.elec5619.stockflow.dto.DateReq;
import com.elec5619.stockflow.dto.OrderSeriesResp;
import com.elec5619.stockflow.dto.OrderValueSeriesResp;
import com.elec5619.stockflow.dto.StockStatusResp;

import java.time.Instant;

public interface DashboardService {
    record MonthWindow(Instant start, Instant end, String yearMonth) {}

    MonthWindow buildMonthWindow(DateReq req);

    OrderSeriesResp getMonthlyOrdersSeries(DateReq req);

    OrderValueSeriesResp getOrderValueSeries(DateReq req);

    StockStatusResp getStockStatus();
}


