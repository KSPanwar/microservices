package com.example.order_service.configuration;

import com.example.order_service.common.filter.CorelationFilter;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient restClient() {
        return RestClient.builder()
                .requestInterceptor((request, body, execution) -> {

                    String traceId = MDC.get(CorelationFilter.TRACE_ID);

                    if (traceId != null && !traceId.isBlank()) {
                        request.getHeaders().set(
                                CorelationFilter.TRACE_ID,
                                traceId
                        );
                    }

                    return execution.execute(request, body);
                })
                .build();
    }
}
