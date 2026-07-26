package com.example.order_service.services;

import com.example.order_service.common.exception.OrderNotFoundException;
import com.example.order_service.common.filter.CorelationFilter;
import com.example.order_service.configuration.ServiceProperties;
import com.example.order_service.database.OrderRepository;
import com.example.order_service.dto.*;
import com.example.order_service.entity.Order;
import com.example.order_service.enums.InventoryStatus;
import com.example.order_service.enums.OrderStatus;
import com.example.order_service.event.OrderCreatedEvent;
import com.example.order_service.kafka.OrderEventProducer;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.bridge.Message;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;


import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestClient restClient;
    private final ServiceProperties serviceProperties;
    private final ProductCacheService productCacheService;
    private final OrderEventProducer orderEventProducer;


    public OrderResponse createOrder(CreateOrderRequest request) {

        log.info("Creating order for customerId={}, productName={}",
                request.customerId(), request.productName());

        UUID productID = productCacheService.getProduct(request.productName());

        Order order = Order.create(request.customerId(),productID,request.quantity());

        //STEP 2: Move the order to status PENDING
        order.modifyStatus(OrderStatus.PENDING);
        //STEP 3: Save to DB
        Order savedOrder = orderRepository.save(order);

        //STEP 4: Publish to kafka
        log.info("Publishing event for customerId={}, productName={}",
                request.customerId(), request.productName());
        OrderCreatedEvent event = new OrderCreatedEvent(savedOrder.getOrderId(),savedOrder.getCustomerId(),savedOrder.getProductId(),savedOrder.getQuantity());
        orderEventProducer.publishOrderCreated(event);
        log.info("Order created successfully. orderId={}", savedOrder.getOrderId());
        return toResponse(savedOrder);
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public OrderResponse getOrder(UUID orderId) {

        Order order = orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        return toResponse(order);
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public List<OrderResponse> getAllOrders() {

        return orderRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void updateOrder(UUID orderId, InventoryStatus status){
        Order order = orderRepository.findByOrderId(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
        if(status == InventoryStatus.FAILED){
            order.modifyStatus(OrderStatus.FAILED);
        }else if(status == InventoryStatus.CONFIRMED){
            order.modifyStatus(OrderStatus.COMPLETED);
        }
    }

    public void deleteOrder(UUID orderId) {

        Order order = orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        orderRepository.delete(order);
        log.info("Order deleted. orderId={}", orderId);
    }

    private OrderResponse toResponse(Order order) {

        return new OrderResponse(
                order.getOrderId(),
                order.getCustomerId(),
                order.getProductId(),
                order.getQuantity(),
                order.getStatus(),
                order.getCreatedAt()
        );
    }
}
