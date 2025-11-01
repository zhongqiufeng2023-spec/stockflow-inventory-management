package com.elec5619.stockflow.repository;

import com.elec5619.stockflow.entity.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase(replace = org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE)
@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create",
        "spring.jpa.show-sql=false",
        "spring.datasource.url=jdbc:h2:mem:testdb1;MODE=PostgreSQL"
})
class ProductRepositoryTest {

    @Autowired
    private ProductRepository repo;

    @Test
    void saveAndQuery_ShouldWork() {
        Product p = new Product();
        p.setName("Apple");
        p.setCategory("Fruit");
        p.setSupplier("S1");
        p.setPrice(new BigDecimal("1.2"));
        Product saved = repo.save(p);

        assertNotNull(saved.getId());

        Page<Product> page = repo.findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCase(
                "app", "veg", PageRequest.of(0, 10));
        assertEquals(1, page.getTotalElements());
    }
}


