package com.elec5619.stockflow.repository;

import com.elec5619.stockflow.entity.*;
import com.elec5619.stockflow.entity.type.OrderStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase(replace = org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE)
@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create",
        "spring.datasource.url=jdbc:h2:mem:testdb4;MODE=PostgreSQL"
})
class OrderItemRepositoryTest {

    @Autowired
    private OrderItemRepository orderItemRepo;
    @Autowired
    private ProductRepository productRepo;
    @Autowired
    private SalesOrderRepository orderRepo;

    @Test
    void findAndDeleteMethods_ShouldWork() {
        Product p = new Product();
        p.setName("A"); p.setCategory("C"); p.setSupplier("S"); p.setPrice(new BigDecimal("1.0"));
        p = productRepo.save(p);

        SalesOrder o = new SalesOrder();
        o.setStatus(OrderStatus.NOT_STARTED); o.setAddress("addr");
        o = orderRepo.save(o);

        OrderItem oi = new OrderItem();
        oi.setOrder(o); oi.setProduct(p); oi.setQuantity(2); oi.setUnitPrice(new BigDecimal("1.0"));
        oi = orderItemRepo.save(oi);

        List<OrderItem> byOrder = orderItemRepo.findByOrder_Id(o.getId());
        assertEquals(1, byOrder.size());

        List<OrderItem> fetched = orderItemRepo.findAllByOrderIdInFetchProduct(List.of(o.getId()));
        assertEquals(1, fetched.size());
        assertEquals(p.getId(), fetched.get(0).getProduct().getId());

        orderItemRepo.deleteByOrder_Id(o.getId());
        assertTrue(orderItemRepo.findById(oi.getId()).isEmpty());
    }
}


