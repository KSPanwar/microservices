package com.example.order_service.dto;

import java.util.UUID;

public record InventoryDto(
        UUID productId,
        Integer quantity
) {
}
