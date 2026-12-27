package com.example.inventoryservice.event;

public record OrderCreatedEvent(String orderId, Long productId, int quantity, String email) { }
