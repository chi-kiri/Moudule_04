package com.example.appointmentservice.dto;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Positive;
import java.time.LocalDateTime;

public record AppointmentRequestDTO(
    @NotNull @Positive Long patientId,
    @NotNull @Positive Long doctorId,
    @NotNull LocalDateTime appointmentDate,
    String reason,
    @Pattern(regexp = "PENDING|CONFIRMED|CANCELLED") String status
) {
}
