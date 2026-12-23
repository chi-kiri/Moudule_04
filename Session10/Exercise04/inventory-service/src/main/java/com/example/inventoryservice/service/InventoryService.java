package com.example.inventoryservice.service;

import com.example.inventoryservice.event.OrderEvent;
import com.example.inventoryservice.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {
    private final InventoryRepository repository;

    public InventoryService(InventoryRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public boolean process(OrderEvent event) {
        if (!repository.insertOrderIfAbsent(event)) {
            return false;
        }
        if (!repository.decreaseStock(event.medicineId(), event.quantity())) {
            throw new IllegalStateException("Không đủ tồn kho cho thuốc ID " + event.medicineId());
        }
        return true;
    }
}
