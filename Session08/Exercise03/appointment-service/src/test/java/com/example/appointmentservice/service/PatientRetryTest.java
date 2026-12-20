package com.example.appointmentservice.service;

import com.example.appointmentservice.client.MedicalResourceClient;
import com.example.appointmentservice.controller.AppointmentController;
import com.example.appointmentservice.exception.GlobalExceptionHandler;
import com.example.appointmentservice.repository.AppointmentRepository;
import io.github.resilience4j.retry.RetryRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = PatientRetryTest.TestApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.NONE,
    properties = {"eureka.client.enabled=false",
        "resilience4j.retry.instances.patientRetry.wait-duration=1ms"})
class PatientRetryTest {
    @Autowired PatientCheckService service;
    @Autowired MedicalResourceClient client;
    @Autowired RetryRegistry registry;

    @BeforeEach
    void resetClient() {
        reset(client);
    }

    @Test
    void temporaryNetworkFailureSucceedsOnSecondAttempt() {
        doThrow(new ResourceAccessException("Connection reset")).doNothing()
            .when(client).checkPatient(1L);

        assertDoesNotThrow(() -> service.checkPatient(1L));
        verify(client, times(2)).checkPatient(1L);
        assertEquals(3, registry.retry("patientRetry").getRetryConfig().getMaxAttempts());
    }

    @Test
    void threeFailuresReturnHttp503AndDoNotSaveAppointment() throws Exception {
        doThrow(new ResourceAccessException("Connection refused")).when(client).checkPatient(1L);
        AppointmentRepository repository = mock(AppointmentRepository.class);
        var appointments = new AppointmentService(repository, client, service);
        var mvc = MockMvcBuilders.standaloneSetup(new AppointmentController(appointments))
            .setControllerAdvice(new GlobalExceptionHandler()).build();

        mvc.perform(post("/api/v1/appointments")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"patientId":1,"doctorId":2,"appointmentDate":"2099-01-01T09:00:00",
                     "reason":"Khám định kỳ"}
                    """))
            .andExpect(status().isServiceUnavailable())
            .andExpect(jsonPath("$.status").value(503))
            .andExpect(jsonPath("$.timestamp").exists())
            .andExpect(jsonPath("$.error").value("Service Unavailable"))
            .andExpect(jsonPath("$.message").value(
                "Hiện tại không thể kiểm tra thông tin bệnh nhân, vui lòng thử lại sau vài giây"));

        verify(client, times(3)).checkPatient(1L);
        verify(client, never()).checkDoctor(anyLong());
        verifyNoInteractions(repository);
    }

    @Test
    void notFoundIsNotRetriedOrConvertedToUnavailable() {
        doThrow(HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found",
            HttpHeaders.EMPTY, new byte[0], null)).when(client).checkPatient(99L);

        var exception = assertThrows(ResponseStatusException.class,
            () -> service.checkPatient(99L));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(client, times(1)).checkPatient(99L);
    }

    @Configuration
    @EnableAutoConfiguration(exclude = {DataSourceAutoConfiguration.class,
        HibernateJpaAutoConfiguration.class, JpaRepositoriesAutoConfiguration.class})
    @Import(PatientCheckService.class)
    static class TestApplication {
        @Bean
        MedicalResourceClient medicalResourceClient() {
            return mock(MedicalResourceClient.class);
        }
    }
}
