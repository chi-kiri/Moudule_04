package com.example.pharmacyservice.service;

import com.example.pharmacyservice.dto.MedicineResponse;
import com.example.pharmacyservice.repository.MedicineRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MedicineService {
    private static final Logger log = LoggerFactory.getLogger(MedicineService.class);
    private final MedicineRepository repository;

    public MedicineService(MedicineRepository repository) { this.repository = repository; }

    @Cacheable(value = "medicines", key = "#id")
    public MedicineResponse getById(Long id) {
        log.info("CACHE MISS: truy vấn database cho medicine id={}", id);
        return repository.findById(id).map(MedicineResponse::from)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy thuốc id=" + id));
    }
}
