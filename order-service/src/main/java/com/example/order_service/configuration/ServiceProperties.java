package com.example.order_service.configuration;


import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "services")
@Getter
@Setter
public class ServiceProperties {

    private Product product;
    private Inventory inventory;

    @Getter
    @Setter
    public static class Product {
        private String url;
    }

    @Getter
    @Setter
    public static class Inventory {
        private String url;
    }
}