package com.example.doctorservice.exception;

import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(RequestNotPermitted.class)
    public ResponseEntity<ApiResponseError> rateLimitExceeded(RequestNotPermitted exception) {
        HttpStatus status = HttpStatus.TOO_MANY_REQUESTS;
        return ResponseEntity.status(status).body(new ApiResponseError(
            LocalDateTime.now(), status.value(), status.getReasonPhrase(),
            "Bạn đã gửi quá 5 request mỗi 10 giây, vui lòng thử lại sau"));
    }
}
