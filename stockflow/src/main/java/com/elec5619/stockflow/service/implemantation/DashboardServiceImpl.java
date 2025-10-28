package com.elec5619.stockflow.service.implemantation;

import com.elec5619.stockflow.dto.DateReq;
import com.elec5619.stockflow.service.DashboardService;
import com.elec5619.stockflow.dto.OrderSeriesResp;
import com.elec5619.stockflow.dto.OrderValueSeriesResp;
import com.elec5619.stockflow.dto.StockStatusResp;
import com.elec5619.stockflow.repository.OrderAggregationRepository;
import com.elec5619.stockflow.repository.InventoryAggregationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {
    private final OrderAggregationRepository aggRepo;
    private final InventoryAggregationRepository inventoryRepo;
    @Override
    public MonthWindow buildMonthWindow(DateReq req) {
        int year = req.year();
        int month = req.month();

        YearMonth ym = YearMonth.of(year, month);
        LocalDateTime startLdt = ym.atDay(1).atStartOfDay();
        LocalDateTime endLdt = ym.atEndOfMonth().atTime(LocalTime.MAX);

        ZoneId zone = ZoneId.systemDefault();
        Instant start = startLdt.atZone(zone).toInstant();
        Instant end = endLdt.atZone(zone).toInstant();

        String yearMonth = String.format("%04d-%02d", year, month);
        log.info("[Dashboard] Month window computed: yearMonth={}, start={}, end={}", yearMonth, start, end);

        
        currentMonthWindow = new MonthWindow(start, end, yearMonth);
        return currentMonthWindow;

    }

    @Override
    public OrderSeriesResp getMonthlyOrdersSeries(DateReq req) {
        MonthWindow w = buildMonthWindow(req);
        var rows = aggRepo.countDailyByCategory(w.start(), w.end());

        java.util.Set<String> categories = new java.util.LinkedHashSet<>();
        java.util.Map<String, java.util.Map<String, Integer>> dayCatQty = new java.util.LinkedHashMap<>();

        for (Object[] r : rows) {
            String day = String.valueOf(r[0]);
            String cat = String.valueOf(r[1]);
            Integer qty = ((Number) r[2]).intValue();
            categories.add(cat);
            dayCatQty.computeIfAbsent(day, k -> new java.util.LinkedHashMap<>()).put(cat, qty);
        }

        // Build continuous day axis for the month
        java.time.YearMonth ym = java.time.YearMonth.parse(w.yearMonth());
        int dim = ym.lengthOfMonth();
        java.util.List<String> days = new java.util.ArrayList<>(dim);
        for (int d = 1; d <= dim; d++) days.add(String.format("%02d", d));

        java.util.Map<String, java.util.List<Integer>> series = new java.util.LinkedHashMap<>();
        for (String cat : categories) {
            java.util.List<Integer> data = new java.util.ArrayList<>(dim);
            for (String d : days) {
                Integer v = dayCatQty.getOrDefault(d, java.util.Map.of()).getOrDefault(cat, 0);
                data.add(v);
            }
            series.put(cat, data);
        }

        return new OrderSeriesResp(days, series);
    }

    @Override
    public OrderValueSeriesResp getOrderValueSeries(DateReq req) {
        // Calculate 6-month window: current month + 5 previous months
        YearMonth current = YearMonth.of(req.year(), req.month());
        YearMonth startMonth = current.minusMonths(5);
        
        LocalDateTime start = startMonth.atDay(1).atStartOfDay();
        LocalDateTime end = current.atEndOfMonth().atTime(LocalTime.MAX);
        
        ZoneId zone = ZoneId.systemDefault();
        Instant startInstant = start.atZone(zone).toInstant();
        Instant endInstant = end.atZone(zone).toInstant();
        
        log.info("[Dashboard] Querying order values from {} to {}", startInstant, endInstant);
        var rows = aggRepo.sumMonthlyValueByCategory(startInstant, endInstant);
        log.info("[Dashboard] Found {} rows for order values", rows.size());
        
        // Build 6 months list
        java.util.List<String> months = new java.util.ArrayList<>();
        for (int i = 0; i < 6; i++) {
            YearMonth month = startMonth.plusMonths(i);
            months.add(month.toString()); // YYYY-MM format
        }
        
        // Group by category and month
        java.util.Set<String> categories = new java.util.LinkedHashSet<>();
        java.util.Map<String, java.util.Map<String, Double>> monthCatValue = new java.util.LinkedHashMap<>();
        
        for (Object[] r : rows) {
            String month = String.valueOf(r[0]);
            String cat = String.valueOf(r[1]);
            Double value = ((Number) r[2]).doubleValue();
            categories.add(cat);
            monthCatValue.computeIfAbsent(month, k -> new java.util.LinkedHashMap<>()).put(cat, value);
        }
        
        // Build series data
        java.util.Map<String, java.util.List<Double>> series = new java.util.LinkedHashMap<>();
        for (String cat : categories) {
            java.util.List<Double> data = new java.util.ArrayList<>();
            for (String month : months) {
                Double value = monthCatValue.getOrDefault(month, java.util.Map.of()).getOrDefault(cat, 0.0);
                data.add(value);
            }
            series.put(cat, data);
        }
        
        return new OrderValueSeriesResp(months, series);
    }


    private MonthWindow currentMonthWindow = null;

    @Override
    public StockStatusResp getStockStatus() {
        log.info("[Dashboard] Querying stock status, currentMonthWindow: {}", currentMonthWindow);

        
        // Get detailed stock items
        var stockItems = inventoryRepo.findStockStatus();
        log.info("[Dashboard] Found {} stock items", stockItems.size());
        
        // Get status counts
        var statusCounts = inventoryRepo.countByStatus();
        log.info("[Dashboard] Found {} status groups", statusCounts.size());
        

        // Get daily sales data for the current month if available
        java.util.Map<Long, java.util.Map<String, Integer>> productDailySales = new java.util.HashMap<>();
        if (currentMonthWindow != null) {
            log.info("[Dashboard] Using month window: {} to {}", currentMonthWindow.start(), currentMonthWindow.end());
            var dailySalesData = inventoryRepo.findDailySalesByProduct(currentMonthWindow.start(), currentMonthWindow.end());
            log.info("[Dashboard] Found {} daily sales records for current month", dailySalesData.size());
            
            for (Object[] row : dailySalesData) {
                Long productId = ((Number) row[0]).longValue();
                String day = (String) row[1];
                Integer quantity = ((Number) row[2]).intValue();
                
                productDailySales.computeIfAbsent(productId, k -> new java.util.HashMap<>())
                               .put(day, quantity);
            }
        }
        
        // Build items list
        java.util.List<StockStatusResp.StockStatusItem> items = new java.util.ArrayList<>();
        for (Object[] row : stockItems) {
            Long inventoryId = ((Number) row[0]).longValue();
            Long productId = ((Number) row[1]).longValue();
            String productName = (String) row[2];
            String category = (String) row[3];
            Integer stockAmount = ((Number) row[4]).intValue();
            String supplier = (String) row[5];
            Integer reorderPoint = ((Number) row[6]).intValue(); 
            Integer safetyLevel = ((Number) row[7]).intValue(); 
            String status = (String) row[8];
            
            // Generate daily sales array for the current month
            java.util.List<Integer> dailySales = new java.util.ArrayList<>();
            if (currentMonthWindow != null) {
                java.time.YearMonth ym = java.time.YearMonth.parse(currentMonthWindow.yearMonth());
                int daysInMonth = ym.lengthOfMonth();
                
                for (int i = 1; i <= daysInMonth; i++) {
                    String dayStr = String.format("%02d", i);
                    Integer sales = productDailySales.getOrDefault(productId, java.util.Map.of()).getOrDefault(dayStr, 0);
                    dailySales.add(sales);
                }
            } else {
                
                for (int i = 0; i < 30; i++) {
                    dailySales.add(0);
                }
            }
            
            items.add(new StockStatusResp.StockStatusItem(inventoryId, productName, category, stockAmount, status, supplier, dailySales));

        }
        
        // Build status counts map
        java.util.Map<String, Integer> counts = new java.util.LinkedHashMap<>();
        for (Object[] row : statusCounts) {
            String status = (String) row[0];
            Integer count = ((Number) row[1]).intValue();
            counts.put(status, count);
        }
        
        return new StockStatusResp(items, counts);
    }
}


