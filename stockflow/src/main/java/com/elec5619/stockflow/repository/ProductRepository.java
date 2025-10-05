package com.elec5619.stockflow.repository;

import com.elec5619.stockflow.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProductRepository
        extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {


    Page<Product> findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCase(
            String nameKw, String categoryKw, Pageable pageable);
}