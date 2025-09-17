package com.elec5619.stockflow.repository;


import com.elec5619.stockflow.entity.Access;
import com.elec5619.stockflow.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TenantRepository extends JpaRepository<Tenant, Long> {
    @Query("select a.tenant from Access a where a.user.id = :uid")
    List<Tenant> findAllByUserId(@Param("uid") Long userId);
}


