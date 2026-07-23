package com.example.InventoryService.entity;

import com.example.InventoryService.dto.InventoryDto;
import com.example.InventoryService.dto.InventoryResponse;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "inventory")
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false,unique = true,updatable = false)
    private UUID productId;

    @Column(nullable = false)
    private Integer quantity;

    @UpdateTimestamp
    private Instant updatedAt;


    public void updateQuantity(Integer quantity){
        this.quantity = quantity;
    }

    public static  Inventory create(InventoryDto inventoryDto){
        return Inventory.builder()
                .productId(inventoryDto.productId())
                .quantity(inventoryDto.quantity())
                .build();
    }

}
