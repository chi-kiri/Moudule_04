package com.example.appointmentservice.service;

import com.example.appointmentservice.client.MedicalResourceClient;
import com.example.appointmentservice.dto.AppointmentRequestDTO;
import com.example.appointmentservice.entity.Appointment;
import com.example.appointmentservice.exception.DoctorUnavailableException;
import com.example.appointmentservice.repository.AppointmentRepository;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AppointmentServiceTest {
    @Test
    void checksBothServicesBeforeSavingIds() {
        AppointmentRepository repository = mock(AppointmentRepository.class);
        MedicalResourceClient client = mock(MedicalResourceClient.class);
        when(repository.save(any(Appointment.class))).thenAnswer(call -> call.getArgument(0));
        var request = new AppointmentRequestDTO(1L, 2L,
            LocalDateTime.of(2027, 1, 1, 9, 0), "Khám định kỳ", null);

        var result = new AppointmentService(repository, client, new PatientCheckService(client)).create(request);

        var order = inOrder(client, repository);
        order.verify(client).checkPatient(1L);
        order.verify(client).checkDoctor(2L);
        order.verify(repository).save(any(Appointment.class));
        assertEquals(1L, result.patientId());
        assertEquals(2L, result.doctorId());
        assertEquals("PENDING", result.status());
    }

    @Test
    void doctorFallbackPreventsSavingAppointment() {
        AppointmentRepository repository = mock(AppointmentRepository.class);
        MedicalResourceClient client = mock(MedicalResourceClient.class);
        var cause = new org.springframework.web.client.ResourceAccessException("Connection refused");
        var error = new MedicalResourceClient(mock(org.springframework.web.client.RestTemplate.class))
            .getDoctorFallback(cause);
        doThrow(new DoctorUnavailableException(error, cause)).when(client).checkDoctor(2L);
        var request = new AppointmentRequestDTO(1L, 2L,
            LocalDateTime.of(2027, 1, 1, 9, 0), "Khám định kỳ", null);

        assertThrows(DoctorUnavailableException.class,
            () -> new AppointmentService(repository, client, new PatientCheckService(client)).create(request));
        verifyNoInteractions(repository);
    }

    @Test
    void missingDoctorPreventsSavingAppointment() {
        AppointmentRepository repository = mock(AppointmentRepository.class);
        MedicalResourceClient client = mock(MedicalResourceClient.class);
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND))
            .when(client).checkDoctor(99L);
        var request = new AppointmentRequestDTO(1L, 99L,
            LocalDateTime.of(2027, 1, 1, 9, 0), "Khám định kỳ", null);

        assertThrows(ResponseStatusException.class,
            () -> new AppointmentService(repository, client, new PatientCheckService(client)).create(request));
        verifyNoInteractions(repository);
    }
}
