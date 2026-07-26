package com.example.InventoryService;

import com.example.InventoryService.common.filter.CorelationFilter;
import com.example.InventoryService.event.InventoryUpdatedEvent;
import lombok.AllArgsConstructor;
import org.slf4j.MDC;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class InventoryEventProducer {

    private static final String TOPIC ="inventory-events";
    private final KafkaTemplate<String, InventoryUpdatedEvent> kafkaTemplate;

    public void publishInventoryUpdated(InventoryUpdatedEvent inventoryUpdatedEvent){

        String traceId = MDC.get(CorelationFilter.TRACE_ID);
        Message<InventoryUpdatedEvent> message = MessageBuilder
                .withPayload(inventoryUpdatedEvent)
                .setHeader(KafkaHeaders.TOPIC, TOPIC)
                .setHeader(CorelationFilter.TRACE_ID, traceId)
                .build();

        kafkaTemplate.send(message);
    }

}
