package com.example.orderservice.entity;

public class Order {
    private final Long id;
    private final String status;

    public Order(Long id, String status) {
        this.id = id;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getStatus() {
        return status;
    }
}
