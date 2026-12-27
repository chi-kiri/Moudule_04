package com.example.pharmacyservice.repository;

import com.example.pharmacyservice.entity.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicineRepository extends JpaRepository<Medicine, Long> { }
