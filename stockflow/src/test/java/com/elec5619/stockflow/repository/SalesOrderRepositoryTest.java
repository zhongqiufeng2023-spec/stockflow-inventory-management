package com.elec5619.stockflow.repository;

import com.elec5619.stockflow.entity.SalesOrder;
import com.elec5619.stockflow.entity.type.OrderStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.*;

@org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase(replace = org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE)
@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create",
        "spring.jpa.show-sql=false",
        "spring.datasource.url=jdbc:h2:mem:testdb2;MODE=PostgreSQL"
})
class SalesOrderRepositoryTest {

    @Autowired
    private SalesOrderRepository repo;

    @Test
    void saveAndFindById_ShouldWork() {
        SalesOrder o = new SalesOrder();
        o.setStatus(OrderStatus.NOT_STARTED);
        o.setAddress("A");
        SalesOrder saved = repo.save(o);
        assertNotNull(saved.getId());
        assertTrue(repo.findById(saved.getId()).isPresent());
    }
}


