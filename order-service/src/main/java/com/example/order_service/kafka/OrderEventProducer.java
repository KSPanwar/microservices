package com.example.order_service.kafka;

import com.example.order_service.common.filter.CorelationFilter;
import com.example.order_service.event.OrderCreatedEvent;
import lombok.AllArgsConstructor;
import org.slf4j.MDC;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class OrderEventProducer {

    private static final String TOPIC = "order-events";
    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;
    public void publishOrderCreated(OrderCreatedEvent event){
        String traceId = MDC.get(CorelationFilter.TRACE_ID);

        Message<OrderCreatedEvent> message = MessageBuilder
                .withPayload(event)
                .setHeader(KafkaHeaders.TOPIC, TOPIC)
                .setHeader(CorelationFilter.TRACE_ID, traceId)
                .build();

        kafkaTemplate.send(message);
    }

}
