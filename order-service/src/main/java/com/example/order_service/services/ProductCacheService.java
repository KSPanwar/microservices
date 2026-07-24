package com.example.order_service.services;

import com.example.order_service.client.ProductClient;
import com.example.order_service.dto.ProductResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Slf4j
@Service
@AllArgsConstructor
public class ProductCacheService {
    private static final String PRODUCT_KEY_PREFIX = "product:name:";
    private static final Duration CACHE_TTL = Duration.ofMinutes(30);

    private final StringRedisTemplate redisTemplate;
    private final ProductClient productClient;

    public UUID getProduct(String productName){
        String key = PRODUCT_KEY_PREFIX+productName;
        String productId = redisTemplate.opsForValue().get(key);

        if(productId!=null){
            log.info("Product Cache HIT for productName={}, productId={}",productName,productId);
            return UUID.fromString(productId);
        }

        log.info("Product Cache miss for productName={}",productName);

        ProductResponse productResponse = productClient.getProduct(productName);
        UUID fetchedProductId = productResponse.productId();
        redisTemplate.opsForValue().set(key,fetchedProductId.toString(),CACHE_TTL);
        log.info("Product Cached successfully for productName={}, productId={}",productName,fetchedProductId);
        return fetchedProductId;
    }


}
