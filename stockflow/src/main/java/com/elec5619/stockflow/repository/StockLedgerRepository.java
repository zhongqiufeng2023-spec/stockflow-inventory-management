package com.elec5619.stockflow.repository;

import com.elec5619.stockflow.entity.StockLedger;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface StockLedgerRepository
        extends JpaRepository<StockLedger, Long>, JpaSpecificationExecutor<StockLedger> {

    boolean existsByRefOrderItem_Id(Long refOrderItemId);
    boolean existsByRefInventory_Id(Long inventoryId);

    @Query(
            value = """
          select sl from StockLedger sl
            left join fetch sl.refInventory inv
            left join fetch inv.product p
            left join fetch sl.createdBy cb
            left join fetch sl.refOrderItem oi
            left join fetch oi.order o
           where sl.id in (
             select max(s2.id) from StockLedger s2 group by s2.refInventory
           )
        """,
            countQuery = """
          select count(distinct s2.refInventory) from StockLedger s2
        """
    )
    Page<StockLedger> findLatestWithFetch(Pageable pageable);
}
