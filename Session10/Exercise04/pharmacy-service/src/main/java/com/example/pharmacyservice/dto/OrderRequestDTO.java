package com.example.pharmacyservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderRequestDTO(
    @NotNull @Positive Long medicineId,
    @NotNull @Positive Integer quantity
) {
}
