package com.example.pharmacyservice.service;

import com.example.pharmacyservice.dto.StockResponseDTO;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WarehouseService {
    private final RestTemplate restTemplate;
    private final String baseUrl;

    public WarehouseService(@Qualifier("warehouseRestTemplate") RestTemplate restTemplate,
                            @Value("${warehouse.base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    @CircuitBreaker(name = "warehouseCB")
    public StockResponseDTO checkStock(Long medicineId) {
        return restTemplate.getForObject(baseUrl + "/api/v1/medicines/{id}/stock",
            StockResponseDTO.class, medicineId);
    }
}
