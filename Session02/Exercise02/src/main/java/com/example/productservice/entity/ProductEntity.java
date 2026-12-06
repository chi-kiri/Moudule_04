package com.example.productservice.entity;

import java.math.BigDecimal;

public class ProductEntity {
    private final Long id;
    private final String name;
    private final String sku;
    private final BigDecimal importPrice;
    private final BigDecimal sellPrice;
    private final int stockQuantity;

    public ProductEntity(Long id, String name, String sku, BigDecimal importPrice,
                         BigDecimal sellPrice, int stockQuantity) {
        this.id = id;
        this.name = name;
        this.sku = sku;
        this.importPrice = importPrice;
        this.sellPrice = sellPrice;
        this.stockQuantity = stockQuantity;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSku() {
        return sku;
    }

    public BigDecimal getImportPrice() {
        return importPrice;
    }

    public BigDecimal getSellPrice() {
        return sellPrice;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }
}
