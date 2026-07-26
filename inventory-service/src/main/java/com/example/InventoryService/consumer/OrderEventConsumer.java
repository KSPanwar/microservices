package com.example.InventoryService.consumer;

import com.example.InventoryService.common.filter.CorelationFilter;
import com.example.InventoryService.dto.InventoryDto;
import com.example.InventoryService.dto.InventoryUpdateDto;
import com.example.InventoryService.event.OrderCreatedEvent;
import com.example.InventoryService.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventConsumer {

    private final InventoryService inventoryService;

    @KafkaListener(
            topics = "order-events",
            groupId = "inventory-service",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeOrderCreated(
            OrderCreatedEvent event,
            @Header(CorelationFilter.TRACE_ID) String traceId
    ) {

        MDC.put(CorelationFilter.TRACE_ID, traceId);

        try {
            log.info(
                    "Received OrderCreatedEvent orderId={}, productId={}, quantity={}",
                    event.orderId(),
                    event.productId(),
                    event.quantity()
            );

            inventoryService.updateInventory(new InventoryUpdateDto(event.orderId(),event.productId(),event.quantity()));

        } finally {
            MDC.remove(CorelationFilter.TRACE_ID);
        }
    }
}
