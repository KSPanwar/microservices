package com.example.order_service.dto;

import com.example.order_service.enums.OrderStatus;

import java.time.Instant;
import java.util.UUID;

public record OrderResponse(
        UUID orderId,
        UUID customerId,
        UUID productId,
        Integer quantity,
        OrderStatus status,
        Instant createdAt
) {
}
