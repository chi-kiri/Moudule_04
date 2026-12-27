package com.example.promotionservice.controller;

import com.example.promotionservice.dto.PromotionRequest;
import com.example.promotionservice.dto.PromotionResponse;
import com.example.promotionservice.service.PromotionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/promotions")
public class PromotionController {
    private final PromotionService service;

    public PromotionController(PromotionService service) { this.service = service; }

    @PutMapping("/{productId}")
    public ResponseEntity<PromotionResponse> updatePromotion(@PathVariable Long productId,
                                                               @RequestBody PromotionRequest request) {
        PromotionResponse response = service.updatePromotion(productId, request);
        HttpStatus status = response.notificationPublished() ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(status).body(response);
    }
}
