package com.example.promotionservice.service;

import com.example.promotionservice.dto.PromotionRequest;
import com.example.promotionservice.dto.PromotionResponse;
import com.example.promotionservice.publisher.PromotionPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;

@Service
public class PromotionService {
    private static final Logger log = LoggerFactory.getLogger(PromotionService.class);
    private final JdbcTemplate jdbc;
    private final PromotionPublisher publisher;

    public PromotionService(JdbcTemplate jdbc, PromotionPublisher publisher) {
        this.jdbc = jdbc;
        this.publisher = publisher;
    }

    public PromotionResponse updatePromotion(Long id, PromotionRequest request) {
        BigDecimal newPrice = request.promotionPrice();
        if (newPrice == null || newPrice.signum() < 0 || newPrice.scale() > 2
                || newPrice.compareTo(new BigDecimal("9999999999.99")) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Giá khuyến mãi không hợp lệ");
        }
        newPrice = newPrice.setScale(2);
        int updated = jdbc.update("UPDATE products SET promotion_price = ? WHERE id = ? AND price >= ?",
                newPrice, id, newPrice);
        if (updated == 0) {
            Integer exists = jdbc.queryForObject("SELECT COUNT(*) FROM products WHERE id = ?", Integer.class, id);
            if (exists == null || exists == 0) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm");
            }
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Giá khuyến mãi không được vượt quá giá gốc");
        }
        // UPDATE đã commit trước khi thông báo cho các Product-Service.
        try {
            long subscribers = publisher.publish(id);
            log.info("Đã gửi product_id={} đến promotion-updates, subscribers={}", id, subscribers);
            return new PromotionResponse(id, newPrice, true, subscribers);
        } catch (DataAccessException e) {
            log.warn("Đã cập nhật giá nhưng chưa gửi được thông báo cho sản phẩm {}", id, e);
            return new PromotionResponse(id, newPrice, false, 0);
        }
    }
}
