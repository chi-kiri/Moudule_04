package com.example.inventoryservice.service;

import com.example.inventoryservice.model.DatabaseInfo;
import com.example.inventoryservice.model.Product;
import com.example.inventoryservice.repository.ProductRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProductService {
    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<Product> findAll() {
        return repository.findAll();
    }

    public DatabaseInfo databaseInfo() {
        return repository.databaseInfo();
    }
}
