package com.example.pharmacyservice.controller;

import com.example.pharmacyservice.dto.PharmacyAlert;
import com.example.pharmacyservice.service.AlertPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/alerts")
public class AlertController {
    private final AlertPublisher publisher;

    public AlertController(AlertPublisher publisher) {
        this.publisher = publisher;
    }

    // API gửi thông báo thủ công giống ví dụ trong đề, không thay đổi tồn kho.
    @PostMapping
    public String send(@RequestBody AlertRequest request) {
        if (!AlertPublisher.CHANNEL.equals(request.topicListen()) || request.type() == null
                || request.type().isBlank() || request.message() == null || request.message().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Thông báo hoặc channel không hợp lệ");
        }
        publisher.publish(new PharmacyAlert(request.type(), request.message()));
        return "Đã gửi thông báo đến kênh : " + AlertPublisher.CHANNEL;
    }

    public record AlertRequest(String topicListen, String type, String message) { }
}
