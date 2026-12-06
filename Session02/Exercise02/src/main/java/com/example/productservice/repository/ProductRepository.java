package com.example.productservice.repository;

import com.example.productservice.entity.ProductEntity;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class ProductRepository {
    private final Map<Long, ProductEntity> products = Map.of(
        1L, new ProductEntity(1L, "Laptop", "LAP-001",
            new BigDecimal("12000000"), new BigDecimal("15000000"), 10)
    );

    public Optional<ProductEntity> findById(Long id) {
        return Optional.ofNullable(products.get(id));
    }
}
