package com.elec5619.stockflow.repository;

import com.elec5619.stockflow.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByOrder_Id(Long orderId);

    void deleteByOrder_Id(Long orderId);
    @Query("""
           select oi
           from OrderItem oi
           join fetch oi.product p
           where oi.order.id in :ids
           """)
    List<OrderItem> findAllByOrderIdInFetchProduct(@Param("ids") Collection<Long> ids);
}
