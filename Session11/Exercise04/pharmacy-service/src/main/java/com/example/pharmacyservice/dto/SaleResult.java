package com.example.pharmacyservice.dto;

public record SaleResult(Status status, String message) {
    public enum Status { SUCCESS, OUT_OF_STOCK, BUSY, NOT_FOUND, INTERRUPTED }
}
