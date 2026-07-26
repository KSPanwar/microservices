package com.example.InventoryService.event;

import java.util.UUID;

public record OrderCreatedEvent(
        UUID orderId,
        UUID customerId,
        UUID productId,
        int quantity
) {
}
