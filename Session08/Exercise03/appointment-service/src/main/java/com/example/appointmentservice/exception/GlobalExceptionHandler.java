package com.example.appointmentservice.exception;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiResponseError> responseStatus(ResponseStatusException exception) {
        return error(exception.getStatus(), exception.getReason());
    }

    @ExceptionHandler(DoctorUnavailableException.class)
    public ResponseEntity<ApiResponseError> doctorFallback(DoctorUnavailableException exception) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(exception.getError());
    }

    @ExceptionHandler(CallNotPermittedException.class)
    public ResponseEntity<ApiResponseError> openCircuit(CallNotPermittedException exception) {
        return error(HttpStatus.SERVICE_UNAVAILABLE,
            "Mạch doctor-service đang OPEN. Vui lòng thử lại sau.");
    }

    @ExceptionHandler(HttpClientErrorException.NotFound.class)
    public ResponseEntity<ApiResponseError> doctorNotFound(HttpClientErrorException.NotFound exception) {
        return error(HttpStatus.NOT_FOUND, "Không tìm thấy bác sĩ.");
    }

    @ExceptionHandler({RestClientException.class, IllegalStateException.class})
    public ResponseEntity<ApiResponseError> doctorUnavailable(Exception exception) {
        return error(HttpStatus.SERVICE_UNAVAILABLE, "Doctor Service không khả dụng.");
    }

    private ResponseEntity<ApiResponseError> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(
            new ApiResponseError(LocalDateTime.now(), status.value(), status.getReasonPhrase(), message));
    }
}
