package com.example.pharmacyservice.controller;

import com.example.pharmacyservice.dto.StockCheckResponseDTO;
import com.example.pharmacyservice.service.WarehouseService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/medicines")
public class StockController {
    private final WarehouseService warehouse;

    public StockController(WarehouseService warehouse) {
        this.warehouse = warehouse;
    }

    @GetMapping("/{id}/stock")
    public StockCheckResponseDTO checkStock(@PathVariable("id") Long id) {
        return warehouse.checkStock(id);
    }
}
