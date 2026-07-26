package com.example.order_service.event;

import com.example.order_service.enums.InventoryStatus;

import java.util.UUID;

public record InventoryUpdatedEvent(
        UUID orderId,
        UUID productId,
        int quantity,
        InventoryStatus status
) {
}
