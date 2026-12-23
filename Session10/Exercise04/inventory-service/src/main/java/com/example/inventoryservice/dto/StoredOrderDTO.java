package com.example.inventoryservice.dto;

import java.time.Instant;

public record StoredOrderDTO(String orderId, long medicineId, int quantity, Instant timestamp) {
}
