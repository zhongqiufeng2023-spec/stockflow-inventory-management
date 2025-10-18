// src/main/java/com/elec5619/stockflow/repository/OrderStatusHistoryRepository.java
package com.elec5619.stockflow.repository;

import com.elec5619.stockflow.entity.OrderStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface OrderStatusHistoryRepository
        extends JpaRepository<OrderStatusHistory, Long>,
        JpaSpecificationExecutor<OrderStatusHistory> { }
