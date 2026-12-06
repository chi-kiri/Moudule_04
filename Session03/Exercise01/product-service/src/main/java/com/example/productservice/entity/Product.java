package com.example.productservice.entity;

import java.math.BigDecimal;

public record Product(Long id, String name, BigDecimal price, Integer stockQuantity, String description) {
}
