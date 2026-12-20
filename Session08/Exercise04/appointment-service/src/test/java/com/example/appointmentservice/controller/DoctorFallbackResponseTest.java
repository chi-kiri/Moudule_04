package com.example.appointmentservice.controller;

import com.example.appointmentservice.client.MedicalResourceClient;
import com.example.appointmentservice.exception.DoctorUnavailableException;
import com.example.appointmentservice.exception.GlobalExceptionHandler;
import com.example.appointmentservice.service.AppointmentService;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class DoctorFallbackResponseTest {
    @Test
    void fallbackReturnsActualHttp503WithStandardJson() throws Exception {
        var cause = new ResourceAccessException("Connection refused");
        var client = new MedicalResourceClient(mock(RestTemplate.class));
        var error = client.getDoctorFallback(cause);
        AppointmentService service = mock(AppointmentService.class);
        when(service.create(any())).thenThrow(new DoctorUnavailableException(error, cause));
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new AppointmentController(service))
            .setControllerAdvice(new GlobalExceptionHandler()).build();

        mvc.perform(post("/api/v1/appointments")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"patientId":1,"doctorId":1,"appointmentDate":"2099-01-01T09:00:00",
                     "reason":"Khám định kỳ"}
                    """))
            .andExpect(status().isServiceUnavailable())
            .andExpect(jsonPath("$.timestamp").exists())
            .andExpect(jsonPath("$.status").value(503))
            .andExpect(jsonPath("$.error").value("Service Unavailable"))
            .andExpect(jsonPath("$.message").value(
                "Hiện tại không thể kiểm tra thông tin bác sĩ, vui lòng thử lại sau vài giây"));
    }
}
