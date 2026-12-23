package com.example.inventoryservice.repository;

import com.example.inventoryservice.dto.MedicineStockDTO;
import com.example.inventoryservice.dto.StoredOrderDTO;
import com.example.inventoryservice.event.OrderEvent;
import java.sql.Timestamp;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class InventoryRepository {
    private final JdbcTemplate jdbc;

    public InventoryRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public boolean insertOrderIfAbsent(OrderEvent event) {
        return jdbc.update("""
            INSERT INTO orders (order_id, medicine_id, quantity, event_timestamp)
            VALUES (?, ?, ?, ?)
            ON CONFLICT (order_id) DO NOTHING
            """, event.orderId(), event.medicineId(), event.quantity(),
            Timestamp.from(event.timestamp())) == 1;
    }

    public boolean decreaseStock(Long medicineId, int quantity) {
        return jdbc.update("""
            UPDATE medicines SET stock = stock - ?
            WHERE id = ? AND stock >= ?
            """, quantity, medicineId, quantity) == 1;
    }

    public List<MedicineStockDTO> findMedicines() {
        return jdbc.query("SELECT id, name, stock FROM medicines ORDER BY id",
            (rs, row) -> new MedicineStockDTO(rs.getLong("id"), rs.getString("name"),
                rs.getInt("stock")));
    }

    public List<StoredOrderDTO> findOrders() {
        return jdbc.query("""
            SELECT order_id, medicine_id, quantity, event_timestamp
            FROM orders ORDER BY processed_at, order_id
            """, (rs, row) -> new StoredOrderDTO(rs.getString("order_id"),
                rs.getLong("medicine_id"), rs.getInt("quantity"),
                rs.getTimestamp("event_timestamp").toInstant()));
    }
}
