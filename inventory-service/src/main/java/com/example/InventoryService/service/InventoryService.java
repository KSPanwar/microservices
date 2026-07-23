package com.example.InventoryService.service;

import com.example.InventoryService.common.exception.InventoryNotFoundException;
import com.example.InventoryService.common.exception.QuantityNotAvailableException;
import com.example.InventoryService.dto.InventoryDto;
import com.example.InventoryService.dto.InventoryResponse;
import com.example.InventoryService.entity.Inventory;
import com.example.InventoryService.repository.InventoryRepo;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@AllArgsConstructor
@Slf4j
public class InventoryService {

    private final InventoryRepo inventoryRepo;

    @Transactional
    public InventoryResponse createInventory(InventoryDto inventoryDto){
        log.info("Creating inventory for productId={}", inventoryDto.productId());
        Inventory inventory = Inventory.create(inventoryDto);
        inventoryRepo.save(inventory);
        return toinventoryResponse(inventory);
    }

    @Transactional
    public InventoryResponse updateInventory(InventoryDto inventoryDto){
        log.info("Updating inventory for product ={} with quantity ={}",inventoryDto.productId(),inventoryDto.quantity());

        int updatedRows = inventoryRepo.deductQuantity(
                inventoryDto.productId(),
                inventoryDto.quantity()
        );

        if (updatedRows == 0) {
            throw new QuantityNotAvailableException(
                    inventoryDto.productId()
            );
        }

        Inventory inventory = inventoryRepo
                .findByProductId(inventoryDto.productId())
                .orElseThrow(() ->
                        new InventoryNotFoundException(
                                inventoryDto.productId()
                        )
                );

        log.info(
                "Inventory updated successfully for productId={}, remainingQuantity={}",
                inventory.getProductId(),
                inventory.getQuantity()
        );

        return toinventoryResponse(inventory);
    }

    @Transactional
    public InventoryResponse getInventory(UUID productId){
        log.info("GET inventory for product ={}",productId);

        Inventory inventory = inventoryRepo.findByProductId(productId)
                .orElseThrow(() -> new InventoryNotFoundException(productId));

        return toinventoryResponse(inventory);
    }

    private  InventoryResponse toinventoryResponse(Inventory inventory){
        return new InventoryResponse(inventory.getProductId(),inventory.getQuantity());
    }
}
