package com.example.InventoryService.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record InventoryDto(

        @NotNull
        UUID productId,

        @NotNull
        @Positive
        Integer quantity
) {
}
