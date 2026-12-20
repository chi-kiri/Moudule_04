package com.example.pharmacyservice.controller;

import com.example.pharmacyservice.dto.BillRequestDTO;
import com.example.pharmacyservice.dto.BillResponseDTO;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RefreshScope
@RequestMapping("/api/v1/bill")
public class BillController {
    private final BigDecimal vatRate;

    public BillController(@Value("${pharmacy.vat-rate}") BigDecimal vatRate) {
        if (vatRate.signum() < 0 || vatRate.compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException("VAT phải nằm trong khoảng 0 đến 100%");
        }
        this.vatRate = vatRate;
    }

    @PostMapping
    public BillResponseDTO calculate(@Valid @RequestBody BillRequestDTO request) {
        BigDecimal medicineTotal = request.medicineTotal().setScale(2, RoundingMode.HALF_UP);
        BigDecimal vatAmount = medicineTotal.multiply(vatRate)
            .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        return new BillResponseDTO(medicineTotal, vatRate, vatAmount,
            medicineTotal.add(vatAmount));
    }
}
