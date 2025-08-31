package com.elec5619.stockflow.entity;

import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.time.Instant;

@Getter @Setter
@Entity
@Table(name = "stock_ledger",
        indexes = {
                @Index(name="ix_sl_sku", columnList="sku"),
                @Index(name="ix_sl_ref_item", columnList="ref_order_item_id")
        })
public class StockLedger {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sku", referencedColumnName = "sku", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "ref_order_item_id")
    private OrderItem refOrderItem;

    @Column(name="create_by_id", nullable = false)
    private Long createById;

    @Column(name="create_at", nullable = false)
    private Instant createAt;

    @Column(name="quantity_delta", nullable = false)
    private Integer quantityDelta;
}
