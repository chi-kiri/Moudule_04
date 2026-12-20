package com.example.pharmacyservice.exception;

import java.time.LocalDateTime;

public record ApiResponseError(LocalDateTime timestamp, int status, String error, String message) {
}
