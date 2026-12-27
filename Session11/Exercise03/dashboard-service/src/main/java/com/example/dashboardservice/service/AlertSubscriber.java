package com.example.dashboardservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class AlertSubscriber implements MessageListener {
    private static final Logger log = LoggerFactory.getLogger(AlertSubscriber.class);
    private final ObjectMapper objectMapper;

    public AlertSubscriber(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            PharmacyAlert alert = objectMapper.readValue(message.getBody(), PharmacyAlert.class);
            log.info("\n=== THÔNG BÁO DASHBOARD QUẢN LÝ ===\nType: {}\nNội dung: {}\n=================================",
                    alert.type(), alert.message());
        } catch (IOException e) {
            log.warn("Thông báo JSON không hợp lệ", e);
        }
    }

    public record PharmacyAlert(String type, String message) { }
}
