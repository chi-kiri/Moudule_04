package com.example.orderservice.service;

import com.example.orderservice.dto.OrderRequest;
import com.example.orderservice.dto.OrderResponse;
import com.example.orderservice.event.OrderCreatedEvent;
import com.example.orderservice.producer.OrderProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.UUID;

@Service
public class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final JdbcTemplate jdbc;
    private final OrderProducer producer;

    public OrderService(JdbcTemplate jdbc, OrderProducer producer) {
        this.jdbc = jdbc;
        this.producer = producer;
    }

    public OrderResponse createOrder(OrderRequest request) {
        if (request.productId() == null || request.productId() <= 0 || request.quantity() <= 0
                || request.email() == null || request.email().isBlank()
                || !request.email().contains("@") || request.email().length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Thông tin đặt hàng không hợp lệ");
        }
        String orderId = UUID.randomUUID().toString();
        // INSERT đã commit trước khi gửi event.
        jdbc.update("INSERT INTO orders (id, product_id, quantity, email, event_status) VALUES (?, ?, ?, ?, ?)",
                orderId, request.productId(), request.quantity(), request.email(), "PENDING");
        OrderCreatedEvent event = new OrderCreatedEvent(orderId, request.productId(), request.quantity(), request.email());
        try {
            producer.sendOrderCreated(event);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Chưa xác nhận được event cho đơn {}", orderId, e);
            return getOrder(orderId);
        } catch (Exception e) {
            log.warn("Chưa xác nhận được event cho đơn {}", orderId, e);
            return getOrder(orderId);
        }
        jdbc.update("UPDATE orders SET event_status = ? WHERE id = ?", "PUBLISHED", orderId);
        log.info("Đã gửi OrderCreatedEvent cho đơn {}", orderId);
        return getOrder(orderId);
    }

    public OrderResponse getOrder(String id) {
        OrderResponse order = jdbc.query("SELECT id, product_id, quantity, email, event_status FROM orders WHERE id = ?",
                rs -> rs.next() ? new OrderResponse(rs.getString("id"), rs.getLong("product_id"),
                        rs.getInt("quantity"), rs.getString("email"), rs.getString("event_status")) : null, id);
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng");
        }
        return order;
    }
}
