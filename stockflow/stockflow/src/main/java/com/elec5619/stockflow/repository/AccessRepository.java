package com.elec5619.stockflow.repository;

import com.elec5619.stockflow.dto.TenantMemberResp;
import com.elec5619.stockflow.dto.TenantRoleResp;
import com.elec5619.stockflow.entity.Access;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AccessRepository extends JpaRepository<Access, Long> {
    boolean existsByTenant_IdAndUser_EmailIgnoreCase(Long tenantId, String email);

    Optional<Access> findByTenant_IdAndUser_EmailIgnoreCase(Long tenantId, String email);

    Optional<Access> findByTenant_IdAndUser_Id(Long tenantId, Long userId);

    @Query("""
        select new com.elec5619.stockflow.dto.TenantRoleResp(t.id, t.name, a.role)
        from Access a
        join a.tenant t
        where a.user.id = :userId
        order by t.id
    """)
    List<TenantRoleResp> findTenantRolesByUserId(@Param("userId") Long userId);
    @Query("""
        select new com.elec5619.stockflow.dto.TenantMemberResp(u.id, u.email, u.name, a.role)
        from Access a
        join a.user u
        where a.tenant.id = :tenantId
        order by u.id
    """)
    List<TenantMemberResp> findMembersByTenantId(@Param("tenantId") Long tenantId);
}

