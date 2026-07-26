package com.example.InventoryService.dto;

import com.example.InventoryService.InventoryStatus;

import java.util.UUID;

public record InventoryUpdateDto(
        UUID orderId,
        UUID productId,
        int quantity
) {
}
