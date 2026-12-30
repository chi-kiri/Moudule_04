package com.example.identityservice.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ProductController {
    public record Product(long id, String name) {}

    @GetMapping("/api/products")
    public List<Product> products() {
        return List.of(new Product(1, "Keyboard"), new Product(2, "Mouse"));
    }
}
