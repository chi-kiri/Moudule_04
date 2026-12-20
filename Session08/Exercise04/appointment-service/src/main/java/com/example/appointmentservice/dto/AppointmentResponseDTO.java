package com.example.appointmentservice.dto;

import com.example.appointmentservice.entity.Appointment;
import java.time.LocalDateTime;

public record AppointmentResponseDTO(Long id, Long patientId, Long doctorId,
        LocalDateTime appointmentDate, String reason, String status) {
    public static AppointmentResponseDTO from(Appointment appointment) {
        return new AppointmentResponseDTO(appointment.getId(), appointment.getPatientId(),
            appointment.getDoctorId(), appointment.getAppointmentDate(),
            appointment.getReason(), appointment.getStatus());
    }
}
