package com.example.InventoryService.service;

import com.example.InventoryService.InventoryEventProducer;
import com.example.InventoryService.InventoryStatus;
import com.example.InventoryService.common.exception.InventoryNotFoundException;
import com.example.InventoryService.common.exception.QuantityNotAvailableException;
import com.example.InventoryService.dto.InventoryDto;
import com.example.InventoryService.dto.InventoryResponse;
import com.example.InventoryService.dto.InventoryUpdateDto;
import com.example.InventoryService.entity.Inventory;
import com.example.InventoryService.event.InventoryUpdatedEvent;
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
    private final InventoryEventProducer inventoryEventProducer;

    @Transactional
    public InventoryResponse createInventory(InventoryDto inventoryDto){
        log.info("Creating inventory for productId={}", inventoryDto.productId());
        Inventory inventory = Inventory.create(inventoryDto);
        inventoryRepo.save(inventory);
        return toinventoryResponse(inventory);
    }

    @Transactional
    public InventoryResponse updateInventory(InventoryUpdateDto inventoryUpdateDto){
        log.info("Updating inventory for orderID ={} product ={} with quantity ={}",inventoryUpdateDto.orderId(),inventoryUpdateDto.productId(),inventoryUpdateDto.quantity());

        int updatedRows = inventoryRepo.deductQuantity(
                inventoryUpdateDto.productId(),
                inventoryUpdateDto.quantity()
        );

        if (updatedRows == 0) {
            inventoryEventProducer.publishInventoryUpdated(new InventoryUpdatedEvent(inventoryUpdateDto.orderId(),inventoryUpdateDto.productId(),inventoryUpdateDto.quantity(),InventoryStatus.FAILED));
            throw new QuantityNotAvailableException(
                    inventoryUpdateDto.productId()
            );
        }

//        Inventory inventory = inventoryRepo
//                .findByProductId(inventoryDto.productId())
//                .orElseThrow(() ->
//                        new InventoryNotFoundException(
//                                inventoryDto.productId()
//                        )
//                );
        inventoryEventProducer.publishInventoryUpdated(new InventoryUpdatedEvent(inventoryUpdateDto.orderId(),inventoryUpdateDto.productId(),inventoryUpdateDto.quantity(),InventoryStatus.CONFIRMED));
        log.info(
                "Inventory updated successfully for orderID ={} productId={}",
                inventoryUpdateDto.orderId(),
                inventoryUpdateDto.productId()
        );

        return toinventoryResponse(Inventory.create(new InventoryDto(inventoryUpdateDto.productId(),inventoryUpdateDto.quantity())));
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
