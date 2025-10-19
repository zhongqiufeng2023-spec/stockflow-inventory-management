package com.elec5619.stockflow.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface OrderAggregationRepository extends Repository<com.elec5619.stockflow.entity.OrderItem, Long> {

    @Query(value = """
        SELECT to_char(so.created_at, 'DD') AS day,
               p.category                     AS category,
               SUM(oi.quantity)               AS qty
        FROM sales_order so
        JOIN order_item oi ON oi.order_id = so.id
        JOIN product p ON p.id = oi.product_id
        WHERE so.created_at >= :start
          AND so.created_at <= :end
        GROUP BY to_char(so.created_at, 'DD'), p.category
        ORDER BY CAST(to_char(so.created_at, 'DD') AS int)
    """, nativeQuery = true)
    List<Object[]> countDailyByCategory(@Param("start") Instant start, @Param("end") Instant end);

    @Query(value = """
        SELECT to_char(so.created_at, 'YYYY-MM') AS month,
               p.category AS category,
               SUM(oi.quantity * oi.unit_price) AS value
        FROM sales_order so
        JOIN order_item oi ON oi.order_id = so.id
        JOIN product p ON p.id = oi.product_id
        WHERE so.created_at >= :start
          AND so.created_at <= :end
        GROUP BY to_char(so.created_at, 'YYYY-MM'), p.category
        ORDER BY to_char(so.created_at, 'YYYY-MM')
    """, nativeQuery = true)
    List<Object[]> sumMonthlyValueByCategory(@Param("start") Instant start, @Param("end") Instant end);
}


