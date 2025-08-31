package com.elec5619.stockflow.entity;

import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.time.Instant;

@Getter @Setter
@Entity
@Table(name = "inventory",
        indexes = @Index(name="ix_inventory_sku", columnList="sku"),
        uniqueConstraints = @UniqueConstraint(name="uq_inventory_sku", columnNames="sku"))
public class Inventory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sku", referencedColumnName = "sku", nullable = false)
    private Product product;

    @Column(name="reorder_point", nullable = false)
    private Integer reorderPoint;

    @Column(name="safety_level", nullable = false)
    private Integer safetyLevel;

    @Column(name="stock_amount")
    private Integer stockAmount;

    @Column(name="create_at", nullable = false)
    private Instant createAt;

    @Column(name="update_at", nullable = false)
    private Instant updateAt;
}
