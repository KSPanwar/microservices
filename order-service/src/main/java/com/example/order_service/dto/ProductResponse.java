package com.example.order_service.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductResponse(
        String productName,
        UUID productId,
        BigDecimal price
) {
}
