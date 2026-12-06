package com.example.customerservice.entity;

public record Customer(Long id, String fullName, String email, String password, String address) {
}
