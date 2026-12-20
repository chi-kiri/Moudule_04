package com.example.appointmentservice.client;

import com.example.appointmentservice.exception.ApiResponseError;
import com.example.appointmentservice.exception.DoctorUnavailableException;
import java.time.LocalDateTime;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

@Component
public class MedicalResourceClient {
    private final RestTemplate restTemplate;

    public MedicalResourceClient(@LoadBalanced RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void checkPatient(Long id) {
        check("http://patient-service/api/v1/patients/{id}", id, "Bệnh nhân");
    }

    @CircuitBreaker(name = "doctorServiceCB", fallbackMethod = "getDoctorFallback")
    public void checkDoctor(Long id) {
        restTemplate.getForEntity("http://doctor-service/api/v1/doctors/{id}", Void.class, id);
    }

    // Fallback phải giữ kiểu trả về và tham số của checkDoctor.
    public void getDoctorFallback(Long id, Exception e) {
        throw new DoctorUnavailableException(getDoctorFallback(e), e);
    }

    public void getDoctorFallback(Long id, HttpClientErrorException.NotFound e) {
        throw e;
    }

    public ApiResponseError getDoctorFallback(Exception e) {
        return new ApiResponseError(LocalDateTime.now(), 503, "Service Unavailable",
            "Hiện tại không thể kiểm tra thông tin bác sĩ, vui lòng thử lại sau vài giây");
    }

    private void check(String url, Long id, String resource) {
        try {
            restTemplate.getForEntity(url, Void.class, id);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                resource + " với ID " + id + " không tồn tại");
        } catch (RestClientException | IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Không thể kết nối service kiểm tra " + resource);
        }
    }
}
