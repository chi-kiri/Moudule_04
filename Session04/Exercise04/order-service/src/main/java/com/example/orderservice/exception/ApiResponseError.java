package com.example.orderservice.exception;

public record ApiResponseError(
    String timestamp,
    int status,
    String error,
    String message
) {
}
