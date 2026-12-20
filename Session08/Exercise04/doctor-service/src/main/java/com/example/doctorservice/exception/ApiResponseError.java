package com.example.doctorservice.exception;

import java.time.LocalDateTime;

public record ApiResponseError(LocalDateTime timestamp, int status, String error, String message) {
}
