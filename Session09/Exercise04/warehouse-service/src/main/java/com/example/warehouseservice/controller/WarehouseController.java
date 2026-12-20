package com.example.warehouseservice.controller;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/medicines")
public class WarehouseController {
    // Dữ liệu mẫu để kiểm tra giao tiếp giữa hai service.
    private final Map<Long, StockResponse> stock = Map.of(
        1L, new StockResponse(1L, "Paracetamol", 100),
        2L, new StockResponse(2L, "Vitamin C", 50));

    @GetMapping("/{id}/stock")
    public StockResponse checkStock(@PathVariable("id") Long id) {
        StockResponse result = stock.get(id);
        if (result == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy thuốc");
        }
        return result;
    }

    public record StockResponse(Long medicineId, String name, int stockQuantity) {
    }
}
