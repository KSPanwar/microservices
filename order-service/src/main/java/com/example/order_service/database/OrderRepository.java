package com.example.order_service.database;

import com.example.order_service.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;


public interface OrderRepository extends JpaRepository<Order,Long> {

    Optional<Order> findByOrderId(UUID orderId);
}
