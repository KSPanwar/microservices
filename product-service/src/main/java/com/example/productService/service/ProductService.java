package com.example.productService.service;

import com.example.productService.common.exception.ProductNotFoundException;
import com.example.productService.database.ProductRepository;
import com.example.productService.dto.CreateProductRequest;
import com.example.productService.dto.GetProductRequest;
import com.example.productService.dto.ProductResponse;
import com.example.productService.entity.Product;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository){
        this.productRepository = productRepository;
    }


    public ProductResponse createProduct(CreateProductRequest createProductRequest){
        Product product = Product.create(createProductRequest.productName(),createProductRequest.price());
        log.info("Creating product productName ={} , quantity ={}",createProductRequest.productName(),createProductRequest.price());
        Product savedProduct = productRepository.save(product);
        log.info("Product Create Successfully productId = {},productName ={}",savedProduct.getProductId(),savedProduct.getProductName());
        return toResponse(savedProduct);
    }

    public ProductResponse getProduct(GetProductRequest getProductRequest){

        log.info("Fetching details for Product :" +getProductRequest.productName());
        Product product =  productRepository.findByProductName(getProductRequest.productName()).orElseThrow(
                () ->    new ProductNotFoundException(getProductRequest.productName())
        );

        log.info("Fetching successfully for productId={},productName ={}", product.getProductId(),product.getProductName());

        return toResponse(product);
    }


    public ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getProductName(),
                product.getProductId(),
                product.getPrice()
        );
    }

}
