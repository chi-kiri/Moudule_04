package com.example.productservice.exception;

public record ApiResponseError(
    String timestamp,
    int status,
    String error,
    String message
) {
}
