package com.example.orderservice.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Order(Long id, Long customerId, LocalDateTime orderDate, BigDecimal totalAmount, String status) {
}
