package com.example.order_service.entity;

import com.example.order_service.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "orders")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private UUID orderId;

    @Column(nullable = false)
    private UUID customerId;

    @Column(nullable = false)
    private UUID productId;

    @Column(nullable = false)
    private Integer quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    public void markCancelled() {
        this.status = OrderStatus.CANCELLED;
    }

    public void markCompleted() {
        this.status = OrderStatus.COMPLETED;
    }

    public void modifyStatus(OrderStatus orderStatus){
        this.status = orderStatus;
    }

    public static Order create(
            UUID customerId,
            UUID productId,
            Integer quantity
    ) {
        return Order.builder()
                .orderId(UUID.randomUUID())
                .customerId(customerId)
                .productId(productId)
                .quantity(quantity)
                .status(OrderStatus.CREATED)
                .build();
    }
}
