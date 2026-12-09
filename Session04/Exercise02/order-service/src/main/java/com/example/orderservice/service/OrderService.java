package com.example.orderservice.service;

import com.example.orderservice.dto.OrderRequestDTO;
import com.example.orderservice.dto.OrderResponseDTO;
import com.example.orderservice.entity.Order;
import com.example.orderservice.exception.OrderNotFoundException;
import com.example.orderservice.repository.OrderRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    // Bài này giả lập giá lấy từ Product Service; chưa gọi qua mạng.
    private static final BigDecimal SIMULATED_UNIT_PRICE = new BigDecimal("100000.00");
    private final OrderRepository repository;

    public OrderService(OrderRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public OrderResponseDTO create(OrderRequestDTO request) {
        BigDecimal totalAmount = SIMULATED_UNIT_PRICE.multiply(BigDecimal.valueOf(request.quantity()));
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
