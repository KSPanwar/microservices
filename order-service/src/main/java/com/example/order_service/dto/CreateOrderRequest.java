package com.example.order_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.util.UUID;


public record CreateOrderRequest(

        @NotNull
        UUID customerId,

        @NotNull
        String productName,

        @Min(1)
        Integer quantity
) {

}
