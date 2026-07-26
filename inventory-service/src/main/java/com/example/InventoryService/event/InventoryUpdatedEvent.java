package com.example.InventoryService.event;

import com.example.InventoryService.InventoryStatus;

import java.util.UUID;

public record InventoryUpdatedEvent(
        UUID orderId,
        UUID productId,
        int quantity,
        InventoryStatus status
) {
}
