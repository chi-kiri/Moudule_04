package com.example.appointmentservice.service;

import com.example.appointmentservice.client.MedicalResourceClient;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PatientCheckService {
    private final MedicalResourceClient client;

    public PatientCheckService(MedicalResourceClient client) {
        this.client = client;
    }

    @Retry(name = "patientRetry", fallbackMethod = "getPatientFallback")
    public void checkPatient(Long id) {
        try {
            client.checkPatient(id);
        } catch (HttpClientErrorException.NotFound exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                "Bệnh nhân với ID " + id + " không tồn tại", exception);
        }
    }

    public void getPatientFallback(Long id, ResourceAccessException exception) {
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
            "Hiện tại không thể kiểm tra thông tin bệnh nhân, vui lòng thử lại sau vài giây",
            exception);
    }
}
