package com.example.productservice.service;

import com.example.productservice.dto.ProductStock;
import com.example.productservice.dto.PurchaseResult;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import java.util.UUID;

import static com.example.productservice.dto.PurchaseResult.Status.*;

@Service
public class ProductService {
    private static final Logger log = LoggerFactory.getLogger(ProductService.class);
    private final JdbcTemplate jdbc;
    private final RedissonClient redisson;
    private final TransactionTemplate transaction;

    public ProductService(JdbcTemplate jdbc, RedissonClient redisson, TransactionTemplate transaction) {
        this.jdbc = jdbc;
        this.redisson = redisson;
        this.transaction = transaction;
    }

    public PurchaseResult purchaseProduct(Long id) {
        RLock lock = redisson.getLock("lock:product:" + id);
        boolean acquired = false;
        try {
            // Chờ lấy khóa, watchdog tự gia hạn trong khi thread đang xử lý.
            lock.lockInterruptibly();
            acquired = true;
            // Transaction commit hoặc rollback trước khi giải phóng khóa.
            return transaction.execute(status -> purchaseInTransaction(id));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new PurchaseResult(INTERRUPTED, "Yêu cầu mua hàng bị gián đoạn!", null);
        } finally {
            if (acquired && lock.isHeldByCurrentThread()) {
                try {
                    lock.unlock();
                } catch (IllegalMonitorStateException e) {
                    log.warn("Lock đã hết hạn cho sản phẩm id={}", id);
                }
            }
        }
    }

    private PurchaseResult purchaseInTransaction(Long id) {
        ProductStock product = getProduct(id);
        if (product == null) {
            return new PurchaseResult(NOT_FOUND, "Không tìm thấy sản phẩm!", null);
        }
        if (product.quantity() <= 0) {
            return new PurchaseResult(OUT_OF_STOCK, "Sản phẩm đã hết hàng!", null);
        }
        // Điều kiện cập nhật bảo vệ tồn kho nếu kết nối Redis bị gián đoạn.
        int updated = jdbc.update("UPDATE products SET quantity = quantity - 1 WHERE id = ? AND quantity > 0", id);
        if (updated == 0) {
            return new PurchaseResult(OUT_OF_STOCK, "Sản phẩm đã hết hàng!", null);
        }
        String orderId = UUID.randomUUID().toString();
        jdbc.update("INSERT INTO purchase_orders (id, product_id) VALUES (?, ?)", orderId, id);
        return new PurchaseResult(SUCCESS, "Mua sản phẩm thành công: " + product.name(), orderId);
    }

    public ProductStock getProduct(Long id) {
        return jdbc.query("SELECT id, name, quantity FROM products WHERE id = ?",
                rs -> rs.next() ? new ProductStock(rs.getLong("id"), rs.getString("name"), rs.getInt("quantity")) : null,
                id);
    }
}
