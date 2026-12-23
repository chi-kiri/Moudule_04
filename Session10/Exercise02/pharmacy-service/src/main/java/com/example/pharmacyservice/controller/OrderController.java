package com.example.pharmacyservice.controller;

import com.example.pharmacyservice.dto.OrderRequestDTO;
import com.example.pharmacyservice.dto.OrderResponseDTO;
import com.example.pharmacyservice.producer.OrderProducer;
import jakarta.validation.Valid;
import java.util.concurrent.CompletableFuture;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
    private final OrderProducer producer;

    public OrderController(OrderProducer producer) {
        this.producer = producer;
    }

    @PostMapping
    public CompletableFuture<OrderResponseDTO> checkout(@Valid @RequestBody OrderRequestDTO request) {
        return producer.sendOrder(request);
    }
}
