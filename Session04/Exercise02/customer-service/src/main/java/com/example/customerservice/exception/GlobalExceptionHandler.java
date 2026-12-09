package com.example.customerservice.exception;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponseError> notFound(ResourceNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiResponseError> unauthorized(InvalidCredentialsException ex) {
        return build(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    @ExceptionHandler({EmailAlreadyExistsException.class, DataIntegrityViolationException.class})
    public ResponseEntity<ApiResponseError> conflict(Exception ex) {
        return build(HttpStatus.CONFLICT, "Email đã tồn tại!");
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiResponseError> badRequest(Exception ex) {
        return build(HttpStatus.BAD_REQUEST, "Dữ liệu yêu cầu không hợp lệ!");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponseError> unexpected(Exception ex) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Có lỗi xảy ra trên hệ thống!");
    }

    private ResponseEntity<ApiResponseError> build(HttpStatus status, String message) {
        String timestamp = LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
        return ResponseEntity.status(status).body(
            new ApiResponseError(timestamp, status.value(), status.getReasonPhrase(), message));
    }
}
