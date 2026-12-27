package com.example.productservice.dto;

public record PurchaseResult(Status status, String message, String orderId) {
    public enum Status { SUCCESS, OUT_OF_STOCK, NOT_FOUND, INTERRUPTED }
}
