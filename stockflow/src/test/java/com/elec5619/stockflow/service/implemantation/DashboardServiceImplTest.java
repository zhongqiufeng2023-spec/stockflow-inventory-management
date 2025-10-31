package com.elec5619.stockflow.service.implemantation;

import com.elec5619.stockflow.dto.DateReq;
import com.elec5619.stockflow.dto.OrderSeriesResp;
import com.elec5619.stockflow.dto.OrderValueSeriesResp;
import com.elec5619.stockflow.dto.StockStatusResp;
import com.elec5619.stockflow.repository.InventoryAggregationRepository;
import com.elec5619.stockflow.repository.OrderAggregationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DashboardServiceImplTest {

    @Mock
    private OrderAggregationRepository aggRepo;

    @Mock
    private InventoryAggregationRepository inventoryRepo;

    @InjectMocks
    private DashboardServiceImpl dashboardService;

    private DateReq dateReq;

    @BeforeEach
    void setUp() {
        dateReq = new DateReq(2024, 3);
    }

    @Test
    void buildMonthWindow_ShouldCreateCorrectWindow() {
        // Act
        com.elec5619.stockflow.service.DashboardService.MonthWindow result = dashboardService.buildMonthWindow(dateReq);

        // Assert
        assertNotNull(result);
        assertEquals("2024-03", result.yearMonth());
        assertNotNull(result.start());
        assertNotNull(result.end());

        LocalDateTime startLdt = LocalDateTime.ofInstant(result.start(), ZoneId.systemDefault());
        LocalDateTime endLdt = LocalDateTime.ofInstant(result.end(), ZoneId.systemDefault());
        assertEquals(1, startLdt.getDayOfMonth());
        assertEquals(31, endLdt.getDayOfMonth());
        assertEquals(2024, startLdt.getYear());
        assertEquals(3, startLdt.getMonthValue());
    }

    @Test
    void getMonthlyOrdersSeries_ShouldReturnSeriesWithData() {
        // Arrange
        YearMonth ym = YearMonth.of(2024, 3);
        LocalDateTime startLdt = ym.atDay(1).atStartOfDay();
        LocalDateTime endLdt = ym.atEndOfMonth().atTime(java.time.LocalTime.MAX);
        Instant start = startLdt.atZone(ZoneId.systemDefault()).toInstant();
        Instant end = endLdt.atZone(ZoneId.systemDefault()).toInstant();

        List<Object[]> rows = List.of(
                new Object[]{"01", "Electronics", 5},
                new Object[]{"02", "Electronics", 3},
                new Object[]{"01", "Books", 2}
        );
        when(aggRepo.countDailyByCategory(start, end)).thenReturn(rows);

        // Act
        OrderSeriesResp result = dashboardService.getMonthlyOrdersSeries(dateReq);

        // Assert
        assertNotNull(result);
        assertNotNull(result.days());
        assertEquals(31, result.days().size()); // March has 31 days
        assertNotNull(result.seriesByCategory());
        assertTrue(result.seriesByCategory().containsKey("Electronics"));
        assertTrue(result.seriesByCategory().containsKey("Books"));
        assertEquals(5, result.seriesByCategory().get("Electronics").get(0)); // Day 01
        assertEquals(2, result.seriesByCategory().get("Books").get(0)); // Day 01
        assertEquals(3, result.seriesByCategory().get("Electronics").get(1)); // Day 02
        verify(aggRepo).countDailyByCategory(any(Instant.class), any(Instant.class));
    }

    @Test
    void getMonthlyOrdersSeries_ShouldHandleEmptyData() {
        // Arrange
        YearMonth ym = YearMonth.of(2024, 3);
        LocalDateTime startLdt = ym.atDay(1).atStartOfDay();
        LocalDateTime endLdt = ym.atEndOfMonth().atTime(java.time.LocalTime.MAX);
        Instant start = startLdt.atZone(ZoneId.systemDefault()).toInstant();
        Instant end = endLdt.atZone(ZoneId.systemDefault()).toInstant();

        when(aggRepo.countDailyByCategory(start, end)).thenReturn(List.of());

        // Act
        OrderSeriesResp result = dashboardService.getMonthlyOrdersSeries(dateReq);

        // Assert
        assertNotNull(result);
        assertEquals(31, result.days().size());
        assertTrue(result.seriesByCategory().isEmpty());
    }

    @Test
    void getOrderValueSeries_ShouldReturn6MonthSeries() {
        // Arrange
        YearMonth current = YearMonth.of(2024, 3);
        YearMonth startMonth = current.minusMonths(5);
        
        LocalDateTime start = startMonth.atDay(1).atStartOfDay();
        LocalDateTime end = current.atEndOfMonth().atTime(java.time.LocalTime.MAX);
        Instant startInstant = start.atZone(ZoneId.systemDefault()).toInstant();
        Instant endInstant = end.atZone(ZoneId.systemDefault()).toInstant();

        List<Object[]> rows = List.of(
                new Object[]{"2023-10", "Total", 1000.0},
                new Object[]{"2023-11", "Total", 1500.0},
                new Object[]{"2024-01", "Total", 2000.0}
        );
        when(aggRepo.sumMonthlyValueByCategory(startInstant, endInstant)).thenReturn(rows);

        // Act
        OrderValueSeriesResp result = dashboardService.getOrderValueSeries(dateReq);

        // Assert
        assertNotNull(result);
        assertEquals(6, result.months().size());
        assertTrue(result.months().contains("2023-10"));
        assertTrue(result.months().contains("2024-03"));
        assertNotNull(result.seriesByCategory());
        assertTrue(result.seriesByCategory().containsKey("Total"));
        assertEquals(1000.0, result.seriesByCategory().get("Total").get(0));
        assertEquals(1500.0, result.seriesByCategory().get("Total").get(1));
        verify(aggRepo).sumMonthlyValueByCategory(any(Instant.class), any(Instant.class));
    }

    @Test
    void getOrderValueSeries_ShouldHandleEmptyData() {
        // Arrange
        YearMonth current = YearMonth.of(2024, 3);
        YearMonth startMonth = current.minusMonths(5);
        
        LocalDateTime start = startMonth.atDay(1).atStartOfDay();
        LocalDateTime end = current.atEndOfMonth().atTime(java.time.LocalTime.MAX);
        Instant startInstant = start.atZone(ZoneId.systemDefault()).toInstant();
        Instant endInstant = end.atZone(ZoneId.systemDefault()).toInstant();

        when(aggRepo.sumMonthlyValueByCategory(startInstant, endInstant)).thenReturn(List.of());

        // Act
        OrderValueSeriesResp result = dashboardService.getOrderValueSeries(dateReq);

        // Assert
        assertNotNull(result);
        assertEquals(6, result.months().size());
        assertTrue(result.seriesByCategory().isEmpty());
    }

    @Test
    void getStockStatus_ShouldReturnStockStatus() {
        // Arrange
        List<Object[]> stockItems = List.of(
                new Object[]{1L, 100L, "Product A", "Electronics", 50, "Supplier1", 10, 5, "adequate"},
                new Object[]{2L, 101L, "Product B", "Books", 3, "Supplier2", 10, 5, "shortage"}
        );
        List<Object[]> statusCounts = List.of(
                new Object[]{"adequate", 1},
                new Object[]{"shortage", 1}
        );
        when(inventoryRepo.findStockStatus()).thenReturn(stockItems);
        when(inventoryRepo.countByStatus()).thenReturn(statusCounts);
        
        // Set currentMonthWindow by calling buildMonthWindow first
        dashboardService.buildMonthWindow(dateReq);
        
        List<Object[]> dailySales = List.of(
                new Object[]{100L, "01", 5},
                new Object[]{100L, "02", 3}
        );
        when(inventoryRepo.findDailySalesByProduct(any(Instant.class), any(Instant.class))).thenReturn(dailySales);

        // Act
        StockStatusResp result = dashboardService.getStockStatus();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.items().size());
        assertEquals(2, result.statusCounts().size());
        assertEquals(1, result.statusCounts().get("adequate"));
        assertEquals(1, result.statusCounts().get("shortage"));
        
        StockStatusResp.StockStatusItem item1 = result.items().get(0);
        assertEquals("Product A", item1.productName());
        assertEquals(50, item1.stockAmount());
        assertEquals("adequate", item1.status());
        assertNotNull(item1.dailySales());
        assertEquals(31, item1.dailySales().size()); // March has 31 days
        
        verify(inventoryRepo).findStockStatus();
        verify(inventoryRepo).countByStatus();
        verify(inventoryRepo).findDailySalesByProduct(any(Instant.class), any(Instant.class));
    }

    @Test
    void getStockStatus_ShouldHandleNoMonthWindow() {
        // Arrange
        java.util.List<Object[]> stockItems = new java.util.ArrayList<>();
        stockItems.add(new Object[]{1L, 100L, "Product A", "Electronics", 50, "Supplier1", 10, 5, "adequate"});
        java.util.List<Object[]> statusCounts = new java.util.ArrayList<>();
        statusCounts.add(new Object[]{"adequate", 1});
        when(inventoryRepo.findStockStatus()).thenReturn(stockItems);
        when(inventoryRepo.countByStatus()).thenReturn(statusCounts);

        // Act - call without setting month window first
        StockStatusResp result = dashboardService.getStockStatus();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.items().size());
        StockStatusResp.StockStatusItem item = result.items().get(0);
        assertNotNull(item.dailySales());
        assertEquals(30, item.dailySales().size()); // Default 30 days when no window
        
        verify(inventoryRepo).findStockStatus();
        verify(inventoryRepo).countByStatus();
        verify(inventoryRepo, never()).findDailySalesByProduct(any(Instant.class), any(Instant.class));
    }

    @Test
    void getStockStatus_ShouldHandleEmptyData() {
        // Arrange
        when(inventoryRepo.findStockStatus()).thenReturn(List.of());
        when(inventoryRepo.countByStatus()).thenReturn(List.of());
        dashboardService.buildMonthWindow(dateReq);

        // Act
        StockStatusResp result = dashboardService.getStockStatus();

        // Assert
        assertNotNull(result);
        assertTrue(result.items().isEmpty());
        assertTrue(result.statusCounts().isEmpty());
    }
}

