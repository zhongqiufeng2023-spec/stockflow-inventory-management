package com.elec5619.stockflow.repository;

import com.elec5619.stockflow.entity.Inventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long>, JpaSpecificationExecutor<Inventory> {

    Optional<Inventory> findByProductId(Long productId);
    boolean existsByProduct_Id(Long productId);
    void deleteByProduct_Id(Long productId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
      select i from Inventory i
       where i.product.id = :productId
    """)
    Optional<Inventory> findForUpdateByProductId(@Param("productId") Long productId);
}
