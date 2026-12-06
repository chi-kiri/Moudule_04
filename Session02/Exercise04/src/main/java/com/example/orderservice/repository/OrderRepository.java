package com.example.orderservice.repository;

import com.example.orderservice.entity.Order;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class OrderRepository {
    private final JdbcTemplate jdbc;

    public OrderRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Order> findById(Long id) {
        return jdbc.query("SELECT id, status FROM orders WHERE id = ?",
            (rs, rowNum) -> new Order(rs.getLong("id"), rs.getString("status")), id)
            .stream().findFirst();
    }
}
