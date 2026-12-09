package com.example.orderservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrderRequestDTO(
    @NotNull(message = "customerId không được để trống")
    @Min(value = 1, message = "customerId phải lớn hơn 0") Long customerId,
    @NotNull(message = "productId không được để trống")
    @Min(value = 1, message = "productId phải lớn hơn 0") Long productId,
    @NotNull(message = "quantity không được để trống")
    @Min(value = 1, message = "quantity phải lớn hơn 0") Integer quantity
) {
}
