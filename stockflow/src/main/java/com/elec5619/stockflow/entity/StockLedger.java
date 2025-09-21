package com.elec5619.stockflow.entity;

import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Getter @Setter
@Entity
@Table(name = "stock_ledger",
        indexes = {
                @Index(name="ix_sl_inventory_id", columnList="inventory_id"),
                @Index(name="ix_sl_ref_item", columnList="ref_order_item_id")
        })
public class StockLedger {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inventory_id", referencedColumnName = "id", nullable = false)
    private Inventory refInventory;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "ref_order_item_id")
    private OrderItem refOrderItem;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "created_by_id", referencedColumnName = "id", nullable = false)
    private User user;

    @CreationTimestamp
    @Column(name="create_at", nullable = false)
    private Instant createAt;

    @Column(name="quantity_delta", nullable = false)
    private Integer quantityDelta;

}
