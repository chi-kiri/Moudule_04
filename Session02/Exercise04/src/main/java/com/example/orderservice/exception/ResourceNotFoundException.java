package com.example.orderservice.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(Long id) {
        super("Order với ID " + id + " không tồn tại trên hệ thống!");
    }
}
