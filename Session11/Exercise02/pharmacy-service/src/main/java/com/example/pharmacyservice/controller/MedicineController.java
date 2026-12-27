package com.example.pharmacyservice.controller;

import com.example.pharmacyservice.dto.MedicineResponse;
import com.example.pharmacyservice.dto.MedicineUpdateRequest;
import java.math.BigDecimal;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.example.pharmacyservice.service.MedicineService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/medicines")
public class MedicineController {
    private final MedicineService service;
    public MedicineController(MedicineService service) { this.service = service; }

    @GetMapping("/{id}")
    public MedicineResponse getById(@PathVariable Long id) { return service.getById(id); }
    @PutMapping("/{id}")
    public MedicineResponse updatePrice(@PathVariable Long id, @RequestBody PriceRequest request) {
        return service.updateMedicine(new MedicineUpdateRequest(id, request.price()));
    }

    public record PriceRequest(BigDecimal price) { }
}
