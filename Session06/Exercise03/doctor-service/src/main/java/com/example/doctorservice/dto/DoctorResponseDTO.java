package com.example.doctorservice.dto;

import com.example.doctorservice.entity.Doctor;

public record DoctorResponseDTO(Long id, String name, String specialization) {
    public static DoctorResponseDTO from(Doctor doctor) {
        return new DoctorResponseDTO(doctor.getId(), doctor.getName(), doctor.getSpecialization());
    }
}
