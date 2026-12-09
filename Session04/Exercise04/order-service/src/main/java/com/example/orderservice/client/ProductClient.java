package com.example.orderservice.client;

import com.example.orderservice.exception.ProductNotFoundException;
import com.example.orderservice.exception.ProductServiceUnavailableException;
import java.math.BigDecimal;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class ProductClient {
    private final RestTemplate restTemplate;

    public ProductClient(@LoadBalanced RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public BigDecimal getUnitPrice(Long productId) {
        try {
            ProductInfo product = restTemplate.getForObject(
                "http://product-service/api/v1/products/{id}", ProductInfo.class, productId);
            if (product == null || product.price() == null) {
                throw new ProductServiceUnavailableException();
            }
            return product.price();
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ProductNotFoundException(productId);
        } catch (RestClientException | IllegalStateException ex) {
            throw new ProductServiceUnavailableException();
        }
    }
}
