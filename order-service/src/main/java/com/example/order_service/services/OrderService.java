package com.example.order_service.services;

import com.example.order_service.common.exception.OrderNotFoundException;
import com.example.order_service.configuration.ServiceProperties;
import com.example.order_service.database.OrderRepository;
import com.example.order_service.dto.*;
import com.example.order_service.entity.Order;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;


import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestClient restClient;
    private final ServiceProperties serviceProperties;


    public OrderResponse createOrder(CreateOrderRequest request) {

        log.info("Creating order for customerId={}, productName={}",
                request.customerId(), request.productName());

        ProductResponse productResponse = restClient
                .get()
                .uri(serviceProperties.getProduct().getUrl() + "/products/{productName}",request.productName())
                .retrieve()
                .body(ProductResponse.class);

        InventoryResponse inventoryResponse = restClient
                .put()
                .uri(serviceProperties.getInventory().getUrl() + "/inventory/{productId}",productResponse.productId())
                .body(new InventoryDto(
                        productResponse.productId(),
                        request.quantity()
                ))
                .retrieve()
                .body(InventoryResponse.class);
        Order order = Order.create(request.customerId(),productResponse.productId(),request.quantity());

        Order savedOrder = orderRepository.save(order);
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
