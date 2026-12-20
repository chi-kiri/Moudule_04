package com.example.pharmacyservice.service;

import com.example.pharmacyservice.dto.StockCheckResponseDTO;
import com.example.pharmacyservice.dto.StockResponseDTO;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

@Service
public class WarehouseService {
    private final RestTemplate restTemplate;
    private final String baseUrl;
    private final LocalInventoryService localInventory;

    public WarehouseService(@Qualifier("warehouseRestTemplate") RestTemplate restTemplate,
                            @Value("${warehouse.base-url}") String baseUrl,
                            LocalInventoryService localInventory) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
        this.localInventory = localInventory;
    }

    @CircuitBreaker(name = "warehouseCB", fallbackMethod = "checkWarehouseFallback")
    public StockCheckResponseDTO checkStock(Long medicineId) {
        StockResponseDTO stock = restTemplate.getForObject(
            baseUrl + "/api/v1/medicines/{id}/stock", StockResponseDTO.class, medicineId);
        if (stock == null) {
            throw new RestClientException("Kho tổng trả về dữ liệu rỗng");
        }
        return new StockCheckResponseDTO(stock.medicineId(), stock.name(),
            stock.stockQuantity(), "WAREHOUSE", "Dữ liệu tồn kho từ kho tổng");
    }

    // Giữ medicineId và kiểu trả về để Resilience4j gọi fallback đúng chữ ký.
    public StockCheckResponseDTO checkWarehouseFallback(Long medicineId, Exception e) {
        StockResponseDTO stock = localInventory.findById(medicineId).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Không thể kết nối kho tổng và chưa có dữ liệu tồn kho cục bộ cho thuốc này", e));
        return new StockCheckResponseDTO(stock.medicineId(), stock.name(),
            stock.stockQuantity(), "LOCAL", checkWarehouseFallback(e));
    }

    public StockCheckResponseDTO checkWarehouseFallback(Long medicineId,
                                                        HttpClientErrorException.NotFound e) {
        throw e;
    }

    public String checkWarehouseFallback(Exception e) {
        return "Không thể kết nối kho tổng. Hệ thống sẽ sử dụng dữ liệu tồn kho cục bộ để tiếp tục giao dịch";
    }
}
