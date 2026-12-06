package com.example.productservice.service;

import com.example.productservice.dto.ProductResponseDTO;
import com.example.productservice.entity.ProductEntity;
import com.example.productservice.repository.ProductRepository;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Optional<ProductResponseDTO> findById(Long id) {
        return productRepository.findById(id).map(this::toResponseDTO);
    }

    private ProductResponseDTO toResponseDTO(ProductEntity product) {
        return new ProductResponseDTO(product.getId(), product.getName(), product.getSellPrice());
    }
}
