package com.example.pharmacyservice.exception;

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
        return error(HttpStatus.valueOf(exception.getStatusCode().value()), exception.getReason());
    }

    @ExceptionHandler(CallNotPermittedException.class)
    public ResponseEntity<ApiResponseError> openCircuit(CallNotPermittedException exception) {
        return error(HttpStatus.SERVICE_UNAVAILABLE,
            "Kho tổng đang tạm ngắt kết nối, vui lòng thử lại sau 20 giây");
    }

    @ExceptionHandler(HttpClientErrorException.NotFound.class)
    public ResponseEntity<ApiResponseError> medicineNotFound(HttpClientErrorException.NotFound exception) {
        return error(HttpStatus.NOT_FOUND, "Không tìm thấy thuốc trong kho tổng");
    }

    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<ApiResponseError> warehouseUnavailable(RestClientException exception) {
        return error(HttpStatus.SERVICE_UNAVAILABLE,
            "Không thể kết nối kho tổng, vui lòng thử lại sau");
    }

    private ResponseEntity<ApiResponseError> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ApiResponseError(
            LocalDateTime.now(), status.value(), status.getReasonPhrase(), message));
    }
}
