package com.example.productService.database;

import com.example.productService.dto.ProductResponse;
import com.example.productService.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product,Long> {

    Optional<Product> findByProductName(String productName);
}
