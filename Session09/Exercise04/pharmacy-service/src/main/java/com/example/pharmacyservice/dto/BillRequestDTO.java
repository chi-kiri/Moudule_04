package com.example.pharmacyservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record BillRequestDTO(
    @NotNull(message = "Tổng tiền thuốc không được để trống")
    @DecimalMin(value = "0.0", message = "Tổng tiền thuốc không được âm")
    BigDecimal medicineTotal
) {
}
