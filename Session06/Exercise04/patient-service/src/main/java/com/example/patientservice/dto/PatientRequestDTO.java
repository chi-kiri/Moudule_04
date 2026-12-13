package com.example.patientservice.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public record PatientRequestDTO(
    @NotBlank(message = "Họ tên bệnh nhân không được để trống") String fullName,
    LocalDate dateOfBirth,
    String gender,
    String phoneNumber,
    String address,
    String medicalHistory
) {
}
