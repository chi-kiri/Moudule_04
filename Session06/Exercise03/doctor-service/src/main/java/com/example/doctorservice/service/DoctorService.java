package com.example.doctorservice.service;

import com.example.doctorservice.dto.DoctorResponseDTO;
import com.example.doctorservice.repository.DoctorRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DoctorService {
    private final DoctorRepository repository;

    public DoctorService(DoctorRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<DoctorResponseDTO> findAll() {
        return repository.findAll().stream().map(DoctorResponseDTO::from).toList();
    }
}
