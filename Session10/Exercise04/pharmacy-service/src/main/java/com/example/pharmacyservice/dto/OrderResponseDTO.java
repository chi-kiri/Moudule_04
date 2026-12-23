package com.example.pharmacyservice.dto;

import com.example.pharmacyservice.event.OrderEvent;

public record OrderResponseDTO(String message, OrderEvent event, String topic,
                               int partition, long offset) {
}
