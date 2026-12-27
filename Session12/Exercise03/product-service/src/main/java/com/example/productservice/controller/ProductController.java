package com.example.productservice.controller;

import com.example.productservice.dto.ProductStock;
import com.example.productservice.dto.PurchaseResult;
import com.example.productservice.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/{id}")
    public ProductStock getProduct(@PathVariable Long id) {
        ProductStock product = productService.getProduct(id);
        if (product == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm");
        }
        return product;
    }

    @PostMapping("/{id}/purchase")
    public ResponseEntity<PurchaseResult> purchase(@PathVariable Long id) {
        PurchaseResult result = productService.purchaseProduct(id);
        HttpStatus status = switch (result.status()) {
            case SUCCESS -> HttpStatus.OK;
            case OUT_OF_STOCK -> HttpStatus.CONFLICT;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case INTERRUPTED -> HttpStatus.SERVICE_UNAVAILABLE;
        };
        return ResponseEntity.status(status).body(result);
    }
}
