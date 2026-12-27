package com.example.promotionservice.publisher;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class PromotionPublisher {
    private final StringRedisTemplate redis;

    public PromotionPublisher(StringRedisTemplate redis) { this.redis = redis; }

    public long publish(Long productId) {
        return redis.convertAndSend("promotion-updates", productId.toString());
    }
}
