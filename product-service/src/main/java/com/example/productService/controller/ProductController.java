package com.example.productService.controller;

import com.example.productService.dto.CreateProductRequest;
import com.example.productService.dto.GetProductRequest;
import com.example.productService.dto.ProductResponse;
import com.example.productService.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping("/create")
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody CreateProductRequest createProductRequest){
        ProductResponse productResponse = productService.createProduct(createProductRequest);
//        return new ResponseEntity<>(productResponse, HttpStatus.CREATED);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productResponse);
    }

    @GetMapping("/{productName}")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable String productName){
        ProductResponse productResponse = productService.getProduct(new GetProductRequest(productName));
        return new ResponseEntity<>(productResponse,HttpStatus.OK);
    }
}
