package com.example.patientservice.service;

import com.example.patientservice.dto.PatientRequestDTO;
import com.example.patientservice.dto.PatientResponseDTO;
import com.example.patientservice.entity.Patient;
import com.example.patientservice.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PatientService {
    private final PatientRepository repository;

    public PatientService(PatientRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public PatientResponseDTO create(PatientRequestDTO request) {
        Patient patient = new Patient(request.fullName(), request.dateOfBirth(),
            request.gender(), request.phoneNumber(), request.address(), request.medicalHistory());
        return PatientResponseDTO.from(repository.save(patient));
    }

    @Transactional(readOnly = true)
    public PatientResponseDTO findById(Long id) {
        return PatientResponseDTO.from(repository.findById(id).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy bệnh nhân")));
    }
}
