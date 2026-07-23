package com.example.productService.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "products")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false,unique = true,updatable = false)
    private String productName;

    @Column(nullable = false,unique = true,updatable = false)
    private UUID productId;

    @Column(nullable = false)
    private BigDecimal price;

    public void modifyPrice(BigDecimal price){
        this.price = price;
    }


    public static Product create(String product_name,BigDecimal price){
        return Product.builder()
                .productId(UUID.randomUUID())
                .price(price)
                .productName(product_name)
                .build();
    }

}
