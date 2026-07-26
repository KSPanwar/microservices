package com.example.order_service.consumer;

import com.example.order_service.common.filter.CorelationFilter;
import com.example.order_service.event.InventoryUpdatedEvent;
import com.example.order_service.services.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class InventoryEventConsumer {

    private final OrderService orderService;

    @KafkaListener(
            topics = "inventory-events",
            groupId = "order-service",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void  consumeInventoryEvent(InventoryUpdatedEvent event, @Header(CorelationFilter.TRACE_ID) String traceId){
        MDC.put(CorelationFilter.TRACE_ID, traceId);
        try {
            log.info(
                    "Received InventoryUpdatedEvent orderId={}, productId={}, quantity={}",
                    event.orderId(),
                    event.productId(),
                    event.quantity()
            );

            orderService.updateOrder(event.orderId(),event.status());

        } finally {
            MDC.remove(CorelationFilter.TRACE_ID);
        }
    }
}
