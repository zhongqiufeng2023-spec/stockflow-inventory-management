package com.elec5619.stockflow.entity;

import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.math.BigDecimal;

@Getter @Setter
@Entity
@Table(name = "order_item",
        indexes = {
                @Index(name="ix_order_item_order", columnList="order_id"),
                @Index(name="ix_order_item_sku", columnList="sku")
        })
public class OrderItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private SalesOrder order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sku", referencedColumnName = "sku", nullable = false)
    private Product product;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name="unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;
}
