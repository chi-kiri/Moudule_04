package com.example.pharmacyservice.dto;

import com.example.pharmacyservice.entity.Medicine;
import java.math.BigDecimal;
import java.io.Serializable;

// Spring Boot mặc định lưu cache Redis bằng JDK serialization (byte array).
public record MedicineResponse(Long id, String name, String unit, BigDecimal price)
        implements Serializable {
    private static final long serialVersionUID = 1L;

    public static MedicineResponse from(Medicine medicine) {
        return new MedicineResponse(medicine.getId(), medicine.getName(),
                medicine.getUnit(), medicine.getPrice());
    }
}
