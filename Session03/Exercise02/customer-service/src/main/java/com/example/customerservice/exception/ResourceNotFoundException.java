package com.example.customerservice.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(Long id) {
        super("Khách hàng với ID " + id + " không tồn tại!");
    }
}
