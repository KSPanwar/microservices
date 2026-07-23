package com.example.InventoryService.repository;

import com.example.InventoryService.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface InventoryRepo extends JpaRepository<Inventory,Long> {

    Optional<Inventory> findByProductId(UUID productId);

    @Modifying
    @Query("""
            UPDATE Inventory i
            SET i.quantity = i.quantity - :quantity
            WHERE i.productId = :productId
            AND i.quantity >= :quantity
            """)
    int deductQuantity(@Param("productId") UUID productId,@Param("quantity") Integer quantity);
}
