package com.elec5619.stockflow.repository;

import com.elec5619.stockflow.entity.Access;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AccessRepository extends JpaRepository<Access, Long> {
    Optional<Access> findByTenant_IdAndUser_EmailIgnoreCase(Long tenantId, String email);
    boolean existsByTenant_IdAndUser_EmailIgnoreCase(Long tenantId, String email);
    Optional<Access> findByUser_IdAndTenant_Id(Long userId, Long tenantId);
    @Query("""
           select a.tenant.id as tenantId, a.role as role
           from Access a
           where a.user.id = :uid
           """)
    List<TenantRoleView> findTenantRolesByUserId(@Param("uid") Long uid);
}

