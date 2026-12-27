package com.example.pharmacyservice.dto;

public record ImportResponse(String medicineName, int quantity, boolean notificationPublished,
                             long subscribers) { }
