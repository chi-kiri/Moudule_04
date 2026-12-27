package com.example.inventoryservice.service;

import com.example.inventoryservice.event.OrderCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

@Service
public class InventoryService {
    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);
    private final JdbcTemplate jdbc;

    public InventoryService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Transactional
    public void processOrder(OrderCreatedEvent event) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM processed_orders WHERE order_id = ?", Integer.class, event.orderId());
        if (count != null && count > 0) {
            log.info("Đơn {} đã xử lý, bỏ qua", event.orderId());
            return;
        }
        int updated = 0;
        if (event.quantity() > 0) {
            updated = jdbc.update("UPDATE inventory_stock SET quantity = quantity - ? WHERE product_id = ? AND quantity >= ?",
                    event.quantity(), event.productId(), event.quantity());
        }
        String status = updated == 1 ? "DEDUCTED" : "REJECTED";
        jdbc.update("INSERT INTO processed_orders (order_id, product_id, quantity, status) VALUES (?, ?, ?, ?)",
                event.orderId(), event.productId(), event.quantity(), status);
        log.info("Xử lý tồn kho đơn {}: {}", event.orderId(), status);
    }

    public Map<String, Object> getStock(Long id) {
        Integer quantity = jdbc.query("SELECT quantity FROM inventory_stock WHERE product_id = ?",
                rs -> rs.next() ? rs.getInt(1) : null, id);
        if (quantity == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm");
        return Map.of("productId", id, "quantity", quantity);
    }

    public Map<String, Object> getProcessedOrder(String orderId) {
        Map<String, Object> result = jdbc.query("SELECT status FROM processed_orders WHERE order_id = ?",
                rs -> rs.next() ? Map.of("orderId", orderId, "status", rs.getString("status")) : null, orderId);
        if (result == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Đơn chưa được xử lý kho");
        return result;
    }
}
