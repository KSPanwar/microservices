package com.example.InventoryService.controller;

import com.example.InventoryService.dto.InventoryDto;
import com.example.InventoryService.dto.InventoryResponse;
import com.example.InventoryService.dto.InventoryUpdateDto;
import com.example.InventoryService.service.InventoryService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RequestMapping("/inventory")
@Slf4j
@RequiredArgsConstructor
@RestController
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping
    public ResponseEntity<InventoryResponse> createInventory(@Valid @RequestBody InventoryDto inventoryDto){
        InventoryResponse inventoryResponse = inventoryService.createInventory(inventoryDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(inventoryResponse);
    }

    @GetMapping("/{productId}")
    public ResponseEntity<InventoryResponse> getInventory(@PathVariable UUID productId){
        InventoryResponse inventoryResponse = inventoryService.getInventory(productId);
        return ResponseEntity.ok(inventoryResponse);
    }

    @PutMapping ("/{productId}")
    public ResponseEntity<InventoryResponse> updateInventory(@Valid @RequestBody InventoryUpdateDto inventoryUpdateDto){
        InventoryResponse inventoryResponse = inventoryService.updateInventory(inventoryUpdateDto);
        return ResponseEntity.ok(inventoryResponse);
    }
}
