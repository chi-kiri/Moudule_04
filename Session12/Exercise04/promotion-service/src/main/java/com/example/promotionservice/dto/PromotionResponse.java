package com.example.promotionservice.dto;

import java.math.BigDecimal;

public record PromotionResponse(Long productId, BigDecimal promotionPrice, boolean notificationPublished,
                                long subscribers) { }
