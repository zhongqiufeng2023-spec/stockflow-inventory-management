package com.elec5619.stockflow.entity;

import com.elec5619.stockflow.entity.type.OrderStatus;
import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.time.Instant;

@Getter @Setter
@Entity
@Table(name = "sales_order")
public class SalesOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private OrderStatus status;

    @Column(nullable = false, length = 255)
    private String address;

    @Column(name="create_at", nullable = false)
    private Instant createAt;

    @Column(name="update_at", nullable = false)
    private Instant updateAt;
}
