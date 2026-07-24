package com.example.order_service.client;

import com.example.order_service.configuration.ServiceProperties;
import com.example.order_service.dto.ProductResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@AllArgsConstructor
public class ProductClient {

    private final RestClient restClient;
    private final ServiceProperties serviceProperties;

    public ProductResponse getProduct(String productName){
        return restClient
                .get()
                .uri(serviceProperties.getProduct().getUrl()
                 + "/products/{productName}",productName)
                .retrieve()
                .body(ProductResponse.class);
    }

}
