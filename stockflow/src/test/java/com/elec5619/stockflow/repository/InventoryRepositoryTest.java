package com.elec5619.stockflow.repository;

import com.elec5619.stockflow.entity.Inventory;
import com.elec5619.stockflow.entity.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase(replace = org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE)
@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create",
        "spring.datasource.url=jdbc:h2:mem:testdb3;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE;INIT=CREATE DOMAIN IF NOT EXISTS TIMESTAMPTZ AS TIMESTAMP"
})
class InventoryRepositoryTest {

    @Autowired
    private InventoryRepository inventoryRepo;
    @Autowired
    private ProductRepository productRepo;

    @Test
    void saveAndFindForUpdate_ShouldWork() {
        Product p = new Product();
        p.setName("N"); p.setCategory("C"); p.setSupplier("S"); p.setPrice(new BigDecimal("2.0"));
        p = productRepo.save(p);

        Inventory inv = new Inventory();
        inv.setProduct(p); inv.setReorderPoint(1); inv.setSafetyLevel(1); inv.setStockAmount(10);
        inventoryRepo.save(inv);

        assertTrue(inventoryRepo.existsByProduct_Id(p.getId()));
        assertTrue(inventoryRepo.findForUpdateByProductId(p.getId()).isPresent());
        inventoryRepo.deleteByProduct_Id(p.getId());
        assertFalse(inventoryRepo.findByProductId(p.getId()).isPresent());
    }
}