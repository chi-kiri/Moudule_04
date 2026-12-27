package com.example.pharmacyservice.dto;

import java.math.BigDecimal;

public record MedicineUpdateRequest(Long id, BigDecimal price) { }
