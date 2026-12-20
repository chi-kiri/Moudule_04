package com.example.pharmacyservice.service;

import com.example.pharmacyservice.dto.StockResponseDTO;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class LocalInventoryService {
    // Tồn kho tại chi nhánh, độc lập với số lượng ở kho tổng.
    private final Map<Long, StockResponseDTO> localStock = Map.of(
        1L, new StockResponseDTO(1L, "Paracetamol", 12),
        2L, new StockResponseDTO(2L, "Vitamin C", 5));

    public Optional<StockResponseDTO> findById(Long medicineId) {
        return Optional.ofNullable(localStock.get(medicineId));
    }
}
