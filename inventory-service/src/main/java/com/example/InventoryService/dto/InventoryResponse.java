package com.example.InventoryService.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record InventoryResponse(
        UUID productId,
        Integer amount
) {
}
