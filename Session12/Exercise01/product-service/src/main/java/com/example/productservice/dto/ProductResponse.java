package com.example.productservice.dto;

import com.example.productservice.entity.Product;

public record ProductResponse(Long id, String name, String description, String imageUrl) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getDescription(), product.getImageUrl());
    }
}
