package com.example.productservice.dto;

import java.math.BigDecimal;

public record ProductResponseDTO(Long id, String name, BigDecimal sellPrice) {
}
