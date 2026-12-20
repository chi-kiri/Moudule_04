package com.example.pharmacyservice.dto;

public record StockResponseDTO(Long medicineId, String name, int stockQuantity) {
}
