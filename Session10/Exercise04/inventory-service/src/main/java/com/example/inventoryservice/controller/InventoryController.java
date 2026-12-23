package com.example.inventoryservice.controller;

import com.example.inventoryservice.dto.MedicineStockDTO;
import com.example.inventoryservice.dto.StoredOrderDTO;
import com.example.inventoryservice.repository.InventoryRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class InventoryController {
    private final InventoryRepository repository;

    public InventoryController(InventoryRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/medicines")
    public List<MedicineStockDTO> medicines() {
        return repository.findMedicines();
    }

    @GetMapping("/orders")
    public List<StoredOrderDTO> orders() {
        return repository.findOrders();
    }
}
