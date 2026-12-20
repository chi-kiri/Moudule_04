package com.example.appointmentservice.exception;

import java.time.LocalDateTime;

public record ApiResponseError(LocalDateTime timestamp, int status, String error, String message) {
}
