package com.example.inventoryservice.event;

import java.time.Instant;

public record OrderEvent(String orderId, Long medicineId, int quantity, Instant timestamp) {
    public OrderEvent {
        if (orderId == null || orderId.isBlank() || orderId.length() > 64
                || medicineId == null || medicineId <= 0 || quantity <= 0 || timestamp == null) {
            throw new IllegalArgumentException("OrderEvent không hợp lệ");
        }
    }
}
