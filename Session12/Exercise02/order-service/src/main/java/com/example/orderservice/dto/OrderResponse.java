package com.example.orderservice.dto;

public record OrderResponse(String orderId, Long productId, int quantity, String email, String eventStatus) { }
