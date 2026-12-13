package com.example.appointmentservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

public record AppointmentRequestDTO(
    @NotNull @Positive Long patientId,
    @NotNull @Positive Long doctorId,
    @NotNull LocalDateTime appointmentDate,
    String reason,
    @Pattern(regexp = "PENDING|CONFIRMED|CANCELLED") String status
) {
}
