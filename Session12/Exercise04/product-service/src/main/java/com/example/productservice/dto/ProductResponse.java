package com.example.productservice.dto;

import com.example.productservice.entity.Product;
import java.math.BigDecimal;

public record ProductResponse(Long id, String name, String description, String imageUrl,
                              BigDecimal price, BigDecimal promotionPrice) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getDescription(),
                product.getImageUrl(), product.getPrice(), product.getPromotionPrice());
    }
}
