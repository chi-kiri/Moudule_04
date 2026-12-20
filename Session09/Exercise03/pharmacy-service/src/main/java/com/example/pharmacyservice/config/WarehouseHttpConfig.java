package com.example.pharmacyservice.config;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class WarehouseHttpConfig {
    @Bean
    public RestTemplate warehouseRestTemplate(RestTemplateBuilder builder,
            @Value("${warehouse.connect-timeout}") Duration connectTimeout,
            @Value("${warehouse.read-timeout}") Duration readTimeout) {
        return builder.setConnectTimeout(connectTimeout).setReadTimeout(readTimeout).build();
    }
}
