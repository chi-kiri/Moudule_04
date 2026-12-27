package com.example.emailservice.event;

public record OrderCreatedEvent(String orderId, Long productId, int quantity, String email) { }
