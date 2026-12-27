package com.example.pharmacyservice.service;

import com.example.pharmacyservice.dto.ImportRequest;
import com.example.pharmacyservice.dto.ImportResponse;
import com.example.pharmacyservice.dto.PharmacyAlert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StockService {
    private static final Logger log = LoggerFactory.getLogger(StockService.class);
    private final JdbcTemplate jdbc;
    private final AlertPublisher publisher;

    public StockService(JdbcTemplate jdbc, AlertPublisher publisher) {
        this.jdbc = jdbc;
        this.publisher = publisher;
    }

    public ImportResponse importStock(ImportRequest request) {
        if (request.medicineName() == null || request.medicineName().isBlank() || request.quantity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tên thuốc và số lượng không hợp lệ");
        }
        String name = request.medicineName().trim();
        int updated = jdbc.update("UPDATE medicine_stock SET quantity = quantity + ? WHERE name = ?",
                request.quantity(), name);
        if (updated == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy thuốc");
        }
        // Câu UPDATE đã commit. Chỉ gửi thông báo sau khi nhập kho thành công.
        PharmacyAlert alert = new PharmacyAlert("IMPORT", "Đã nhập " + request.quantity() + " hộp " + name);
        try {
            long subscribers = publisher.publish(alert);
            return new ImportResponse(name, request.quantity(), true, subscribers);
        } catch (DataAccessException e) {
            // Nhập kho đã thành công; Redis lỗi không làm nhập hàng lần nữa.
            log.warn("Đã nhập kho nhưng không gửi được thông báo Redis", e);
            return new ImportResponse(name, request.quantity(), false, 0);
        }
    }

    public long getQuantity(String name) {
        Long quantity = jdbc.query("SELECT quantity FROM medicine_stock WHERE name = ?",
                rs -> rs.next() ? rs.getLong(1) : null, name);
        if (quantity == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy thuốc");
        }
        return quantity;
    }
}
