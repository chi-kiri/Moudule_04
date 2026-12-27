package com.example.pharmacyservice.service;

import com.example.pharmacyservice.dto.PharmacyAlert;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class AlertPublisher {
    public static final String CHANNEL = "pharmacy-alerts";
    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    public AlertPublisher(StringRedisTemplate redis, ObjectMapper objectMapper) {
        this.redis = redis;
        this.objectMapper = objectMapper;
    }

    public long publish(PharmacyAlert alert) {
        try {
            String json = objectMapper.writeValueAsString(alert);
            return redis.convertAndSend(CHANNEL, json);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Không thể chuyển thông báo sang JSON", e);
        }
    }
}
