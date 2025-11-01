package com.elec5619.stockflow.repository;

import com.elec5619.stockflow.entity.*;
import com.elec5619.stockflow.entity.type.OrderStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase(replace = org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE)
@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create",
        "spring.datasource.url=jdbc:h2:mem:testdb5;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE;INIT=CREATE DOMAIN IF NOT EXISTS TIMESTAMPTZ AS TIMESTAMP"
})
class StockLedgerRepositoryTest {

    @Autowired private StockLedgerRepository ledgerRepo;
    @Autowired private InventoryRepository inventoryRepo;
    @Autowired private ProductRepository productRepo;
    @Autowired private OrderItemRepository orderItemRepo;
    @Autowired private SalesOrderRepository orderRepo;
    @Autowired private UserRepository userRepo;

    @Test
    void saveAndExistsByRefOrderItem_ShouldWork() {
        Product p = new Product();
        p.setName("N"); p.setCategory("C"); p.setSupplier("S"); p.setPrice(new BigDecimal("1.0"));
        p = productRepo.save(p);

        Inventory inv = new Inventory();
        inv.setProduct(p); inv.setReorderPoint(0); inv.setSafetyLevel(0); inv.setStockAmount(5);
        inv = inventoryRepo.save(inv);

        SalesOrder o = new SalesOrder(); o.setStatus(OrderStatus.NOT_STARTED); o.setAddress("addr");
        o = orderRepo.save(o);
        OrderItem oi = new OrderItem(); oi.setOrder(o); oi.setProduct(p); oi.setQuantity(1); oi.setUnitPrice(new BigDecimal("1.0"));
        oi = orderItemRepo.save(oi);

        User u = new User();
        u.setName("U");
        u.setEmail("u@example.com");
        u.setHashedPassword("x");
        u = userRepo.save(u);

        StockLedger sl = new StockLedger();
        sl.setRefInventory(inv); sl.setRefOrderItem(oi); sl.setQuantityDelta(-1); sl.setCreatedBy(u);
        ledgerRepo.save(sl);

        assertTrue(ledgerRepo.existsByRefOrderItem_Id(oi.getId()));
    }
}


