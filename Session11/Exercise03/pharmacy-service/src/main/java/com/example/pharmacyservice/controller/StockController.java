package com.example.pharmacyservice.controller;

import com.example.pharmacyservice.dto.ImportRequest;
import com.example.pharmacyservice.dto.ImportResponse;
import com.example.pharmacyservice.service.StockService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/stock")
public class StockController {
    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @PostMapping("/imports")
    public ImportResponse importStock(@RequestBody ImportRequest request) {
        return stockService.importStock(request);
    }

    @GetMapping("/{medicineName}")
    public Map<String, Object> getStock(@PathVariable String medicineName) {
        return Map.of("medicineName", medicineName, "quantity", stockService.getQuantity(medicineName));
    }
}
