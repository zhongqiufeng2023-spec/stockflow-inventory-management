package com.elec5619.stockflow.entity;

import com.elec5619.stockflow.entity.type.OrderStatus;
import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Getter @Setter
@Entity
@Table(name = "order_status_history",
        indexes = @Index(name="ix_osh_order", columnList="ref_order_id"))
public class OrderStatusHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ref_order_id", nullable = false)
    private SalesOrder order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_id", referencedColumnName = "id", nullable = false)
    private User user;

    @CreationTimestamp
    @Column(name="created_at", nullable = false)
    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    @Column(name="to_status", nullable = false, length = 32)
    private OrderStatus toStatus;

}
