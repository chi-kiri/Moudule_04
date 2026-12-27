package com.example.productservice.subscriber;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;

@Service
public class PromotionSubscriber implements MessageListener {
    private static final Logger log = LoggerFactory.getLogger(PromotionSubscriber.class);
    private final CacheManager cacheManager;

    public PromotionSubscriber(CacheManager cacheManager) { this.cacheManager = cacheManager; }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        Long productId;
        try {
            productId = Long.valueOf(body);
            if (productId <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            log.warn("Product id không hợp lệ: {}", body);
            return;
        }
        Cache cache = cacheManager.getCache("products");
        if (cache == null) throw new IllegalStateException("Không tìm thấy cache products");
        cache.evict(productId);
        log.info("Đã xóa cache sản phẩm id={} từ promotion-updates", productId);
    }
}
