package com.example.orderservice.client;

import java.math.BigDecimal;

public record ProductInfo(Long id, String name, BigDecimal price, Integer stockQuantity) {
}
