package com.elec5619.stockflow.repository;

import com.elec5619.stockflow.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.repository.query.Param;

import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InventoryAggregationRepository extends JpaRepository<Inventory, Long> {

    @Query(value = """
        SELECT i.id,

               p.id as product_id,
               p.name as product_name,
               p.category,
               i.stock_amount,
               p.supplier,
               i.reorder_point,
               i.safety_level,
               CASE 
                   WHEN i.stock_amount < i.reorder_point THEN 'shortage'
                   WHEN i.stock_amount < i.safety_level THEN 'normal'

                   ELSE 'adequate'
               END as status
        FROM inventory i
        JOIN product p ON p.id = i.product_id
        ORDER BY i.stock_amount ASC
    """, nativeQuery = true)
    List<Object[]> findStockStatus();

    @Query(value = """
        SELECT CASE 

                   WHEN i.stock_amount < i.reorder_point THEN 'shortage'
                   WHEN i.stock_amount < i.safety_level THEN 'normal'

                   ELSE 'adequate'
               END as status,
               COUNT(*) as count
        FROM inventory i
        GROUP BY CASE 

                   WHEN i.stock_amount < i.reorder_point THEN 'shortage'
                   WHEN i.stock_amount < i.safety_level THEN 'normal'

                   ELSE 'adequate'
               END
        ORDER BY status
    """, nativeQuery = true)
    List<Object[]> countByStatus();


    @Query(value = """
        SELECT oi.product_id,
               to_char(so.created_at, 'DD') as day,
               SUM(oi.quantity) as daily_quantity
        FROM sales_order so
        JOIN order_item oi ON oi.order_id = so.id
        WHERE so.created_at >= :startDate
          AND so.created_at <= :endDate
          AND so.status = 'COMPLETED'
        GROUP BY oi.product_id, to_char(so.created_at, 'DD')
        ORDER BY oi.product_id, to_char(so.created_at, 'DD')
    """, nativeQuery = true)
    List<Object[]> findDailySalesByProduct(@Param("startDate") java.time.Instant startDate,
                                          @Param("endDate") java.time.Instant endDate);

}
