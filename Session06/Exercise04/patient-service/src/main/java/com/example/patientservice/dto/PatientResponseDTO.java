package com.example.patientservice.dto;

import com.example.patientservice.entity.Patient;
import java.time.LocalDate;

public record PatientResponseDTO(
    Long id,
    String fullName,
    LocalDate dateOfBirth,
    String gender,
    String phoneNumber,
    String address,
    String medicalHistory
) {
    public static PatientResponseDTO from(Patient patient) {
        return new PatientResponseDTO(patient.getId(), patient.getFullName(),
            patient.getDateOfBirth(), patient.getGender(), patient.getPhoneNumber(),
            patient.getAddress(), patient.getMedicalHistory());
    }
}
