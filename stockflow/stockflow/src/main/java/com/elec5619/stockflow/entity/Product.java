package com.elec5619.stockflow.entity;

import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.math.BigDecimal;

@Getter @Setter
@Entity
@Table(name = "product")
public class Product {
    @Id
    @Column(length = 255)
    private String sku;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(nullable = false, length = 255)
    private String category;

    @Column(nullable = false, length = 255)
    private String supplier;

    @Column(name = "price", nullable = false, precision = 12, scale = 2)
    private BigDecimal price;
}
