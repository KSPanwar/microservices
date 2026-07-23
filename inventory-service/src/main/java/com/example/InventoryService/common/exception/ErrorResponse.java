package com.example.InventoryService.common.exception;

import java.time.Instant;


public record ErrorResponse(Instant timestamp, int status, String error, String path) {
}

