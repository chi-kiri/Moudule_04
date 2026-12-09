package com.example.orderservice.exception;

public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(Long id) {
        super("Order với ID " + id + " không tồn tại trên hệ thống!");
    }
}
