package com.example.pharmacyservice.service;

import com.example.pharmacyservice.dto.MedicineResponse;
import com.example.pharmacyservice.dto.MedicineUpdateRequest;
import com.example.pharmacyservice.entity.Medicine;
import java.math.BigDecimal;
import org.springframework.cache.annotation.CacheEvict;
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
    @CacheEvict(value = "medicines", key = "#medicine.id")
    public MedicineResponse updateMedicine(MedicineUpdateRequest medicine) {
        BigDecimal price = medicine.price();
        if (price == null || price.signum() < 0 || price.scale() > 2
                || price.compareTo(new BigDecimal("9999999999.99")) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Giá thuốc không hợp lệ");
        }
        Medicine existing = repository.findById(medicine.id())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy thuốc id=" + medicine.id()));
        existing.setPrice(price.setScale(2));
        // saveAndFlush chạy và commit trong transaction của repository trước khi cache bị xóa.
        Medicine saved = repository.saveAndFlush(existing);
        log.info("Đã cập nhật giá thuốc id={}, price={}", saved.getId(), saved.getPrice());
        return MedicineResponse.from(saved);
    }
}
