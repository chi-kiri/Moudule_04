package com.example.orderservice.event;

public record OrderCreatedEvent(String orderId, Long productId, int quantity, String email) { }
