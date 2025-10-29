package com.elec5619.stockflow.entity;

import jakarta.persistence.*;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Table;
import lombok.Getter; import lombok.Setter;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

import jakarta.validation.constraints.*;
import org.hibernate.annotations.*;

@Getter @Setter
@Entity
@Table(
        name = "inventory",
        uniqueConstraints = @UniqueConstraint(name="uq_inventory_product_id", columnNames="product_id")
)
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false, unique = true)
    private Product product;

    @PositiveOrZero
    @Column(name="reorder_point", nullable = false)
    private Integer reorderPoint;

    @PositiveOrZero
    @Column(name="safety_level", nullable = false)
    private Integer safetyLevel;

    @PositiveOrZero
    @Column(name="stock_amount", nullable = false)
    private Integer stockAmount;

    @Version
    private Integer version;

    @CreationTimestamp
    @Column(name="created_at", nullable = false, updatable = false, columnDefinition = "timestamptz")
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name="updated_at", nullable = false, columnDefinition = "timestamptz")
    private Instant updatedAt;

    @OneToMany(
            mappedBy = "refInventory",
            cascade = CascadeType.ALL,       
            orphanRemoval = true
    )
    private Set<StockLedger> ledgers = new HashSet<>();
}

