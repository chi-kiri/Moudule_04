package com.example.pharmacyservice.dto;

public record StockCheckResponseDTO(Long medicineId, String name, int stockQuantity,
                                    String source, String message) {
}
