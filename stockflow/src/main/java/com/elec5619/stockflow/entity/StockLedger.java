package com.elec5619.stockflow.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.data.annotation.CreatedBy;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "stock_ledger",
        indexes = {
                @Index(name = "ix_sl_inventory_id", columnList = "inventory_id"),
                @Index(name = "ix_sl_ref_item", columnList = "ref_order_item_id")
        })
public class StockLedger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inventory_id", nullable = false)
    private Inventory refInventory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ref_order_item_id")
    private OrderItem refOrderItem;

    @CreatedBy
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_id", nullable = false)
    private User createdBy;

    @CreationTimestamp
    @Column(name = "create_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "quantity_delta", nullable = false)
    private Integer quantityDelta;
}
