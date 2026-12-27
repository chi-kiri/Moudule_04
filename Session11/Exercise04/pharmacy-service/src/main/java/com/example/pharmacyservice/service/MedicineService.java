package com.example.pharmacyservice.service;

import com.example.pharmacyservice.dto.MedicineStock;
import com.example.pharmacyservice.dto.SaleResult;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;

import static com.example.pharmacyservice.dto.SaleResult.Status.*;

@Service
public class MedicineService {
    private static final Logger log = LoggerFactory.getLogger(MedicineService.class);
    private final JdbcTemplate jdbc;
    private final RedissonClient redisson;

    public MedicineService(JdbcTemplate jdbc, RedissonClient redisson) {
        this.jdbc = jdbc;
        this.redisson = redisson;
    }

    public SaleResult sellMedicine(Long id) {
        RLock lock = redisson.getLock("lock:medicine:" + id);
        boolean acquired = false;
        try {
            acquired = lock.tryLock(3, 5, TimeUnit.SECONDS);
            if (!acquired) {
                return new SaleResult(BUSY, "Sản phẩm đang được thanh toán, vui lòng thử lại!");
            }
            log.info("Đã lấy lock cho thuốc id={}", id);
            MedicineStock medicine = getMedicine(id);
            if (medicine == null) {
                return new SaleResult(NOT_FOUND, "Không tìm thấy thuốc!");
            }
            if (medicine.quantity() <= 0) {
                return new SaleResult(OUT_OF_STOCK, "Sản phẩm đã hết hàng!");
            }
            // Điều kiện quantity > 0 bảo vệ tồn kho ngay cả khi lease hết hạn.
            int updated = jdbc.update("UPDATE medicines SET quantity = quantity - 1 WHERE id = ? AND quantity > 0", id);
            if (updated == 0) {
                return new SaleResult(OUT_OF_STOCK, "Sản phẩm đã hết hàng!");
            }
            return new SaleResult(SUCCESS, "Thanh toán thành công thuốc: " + medicine.name());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new SaleResult(INTERRUPTED, "Thanh toán bị gián đoạn!");
        } finally {
            // Chỉ thread đang sở hữu lock mới được unlock.
            if (acquired && lock.isHeldByCurrentThread()) {
                try {
                    lock.unlock();
                } catch (IllegalMonitorStateException e) {
                    log.warn("Lock đã hết hạn cho thuốc id={}", id);
                }
            }
        }
    }

    public MedicineStock getMedicine(Long id) {
        return jdbc.query("SELECT id, name, quantity FROM medicines WHERE id = ?",
                rs -> rs.next() ? new MedicineStock(rs.getLong("id"), rs.getString("name"), rs.getInt("quantity")) : null,
                id);
    }
}
