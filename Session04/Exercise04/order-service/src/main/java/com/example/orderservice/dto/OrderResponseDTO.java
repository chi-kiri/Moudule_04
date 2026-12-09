package com.example.orderservice.dto;

import com.example.orderservice.entity.Order;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderResponseDTO(
    Long id,
    Long customerId,
    Long productId,
    LocalDateTime orderDate,
    BigDecimal totalAmount
) {
    public static OrderResponseDTO from(Order order) {
        return new OrderResponseDTO(order.getId(), order.getCustomerId(),
            order.getProductId(), order.getOrderDate(), order.getTotalAmount());
    }
}
