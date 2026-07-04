package com.example.order_processing_system.event;

import lombok.Getter;
import java.time.LocalDateTime;

@Getter
public class OrderCreatedEvent {
    private final Long orderId;
    private final String customerEmail;
    private final Double totalAmount;
    private final LocalDateTime createdAt;

    public OrderCreatedEvent(Long orderId, String customerEmail, Double totalAmount) {
        this.orderId = orderId;
        this.customerEmail = customerEmail;
        this.totalAmount = totalAmount;
        this.createdAt = LocalDateTime.now();
    }
}