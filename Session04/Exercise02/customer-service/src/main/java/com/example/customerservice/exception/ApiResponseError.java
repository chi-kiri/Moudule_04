package com.example.customerservice.exception;

public record ApiResponseError(
    String timestamp,
    int status,
    String error,
    String message
) {
}
