package com.example.productService.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductResponse(
        String productName,
        UUID productId,
        BigDecimal price
) {
}
