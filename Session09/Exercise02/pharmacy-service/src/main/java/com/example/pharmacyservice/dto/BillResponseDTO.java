package com.example.pharmacyservice.dto;

import java.math.BigDecimal;

public record BillResponseDTO(BigDecimal medicineTotal, BigDecimal vatRate,
                              BigDecimal vatAmount, BigDecimal totalAmount) {
}
