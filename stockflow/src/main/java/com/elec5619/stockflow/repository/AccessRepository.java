package com.elec5619.stockflow.repository;

import com.elec5619.stockflow.entity.Access;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AccessRepository extends JpaRepository<Access, Long> {
    Optional<Access> findByTenant_IdAndUser_Id(Long tenantId, Long userId);

    @Query("""
         select distinct t.name
         from Access a
         join a.tenant t
         where a.user.id = :userId
         order by t.name asc
         """)
    List<String> findTenantNamesByUserId(@Param("userId") Long userId);

    boolean existsByUser_IdAndTenant_Id(Long id, Long tenantId);

    @Modifying
    void deleteByTenant_IdAndUser_Id(Long tenantId, Long userId);

    Page<Access> findAll(Specification<Access> spec, Pageable pageable);
}

