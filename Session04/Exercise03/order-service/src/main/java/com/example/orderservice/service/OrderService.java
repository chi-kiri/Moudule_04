package com.example.orderservice.service;

import com.example.orderservice.dto.OrderRequestDTO;
import com.example.orderservice.dto.OrderResponseDTO;
import com.example.orderservice.entity.Order;
import com.example.orderservice.exception.OrderNotFoundException;
import com.example.orderservice.repository.OrderRepository;
import com.example.orderservice.client.ProductClient;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final OrderRepository repository;
    private final ProductClient productClient;

    public OrderService(OrderRepository repository, ProductClient productClient) {
        this.repository = repository;
        this.productClient = productClient;
    }

    @Transactional
    public OrderResponseDTO create(OrderRequestDTO request) {
        BigDecimal totalAmount = productClient.getUnitPrice(request.productId())
            .multiply(BigDecimal.valueOf(request.quantity()));
        Order order = new Order(request.customerId(), request.productId(),
            LocalDateTime.now(), totalAmount);
        return OrderResponseDTO.from(repository.saveAndFlush(order));
    }

    @Transactional(readOnly = true)
    public OrderResponseDTO findById(Long id) {
        return OrderResponseDTO.from(repository.findById(id)
            .orElseThrow(() -> new OrderNotFoundException(id)));
    }
}
