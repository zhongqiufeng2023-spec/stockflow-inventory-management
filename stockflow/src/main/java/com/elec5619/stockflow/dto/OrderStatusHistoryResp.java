package com.elec5619.stockflow.dto;

import com.elec5619.stockflow.entity.OrderStatusHistory;
import com.elec5619.stockflow.entity.User;
import com.elec5619.stockflow.entity.type.OrderStatus;
import lombok.Data;

import java.time.Instant;

@Data
public class OrderStatusHistoryResp {
    private Long id;
    private Long refOrderId;
    private Long createdById;
    private String createdByName;
    private Instant createdAt;
    private OrderStatus toStatus;

    public static OrderStatusHistoryResp fromEntity(OrderStatusHistory e) {
        OrderStatusHistoryResp resp = new OrderStatusHistoryResp();
        resp.setId(e.getId());
        resp.setRefOrderId(e.getOrder() != null ? e.getOrder().getId() : null);
        User u = e.getUser();
        resp.setCreatedById(u != null ? u.getId() : null);
        resp.setCreatedByName(u != null ? (u.getName() != null ? u.getName() : "SYSTEM") : "SYSTEM");
        resp.setCreatedAt(e.getCreatedAt());
        resp.setToStatus(e.getToStatus());
        return resp;
    }
}
