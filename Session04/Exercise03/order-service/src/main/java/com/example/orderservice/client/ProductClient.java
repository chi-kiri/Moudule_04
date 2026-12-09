package com.example.orderservice.client;

import com.example.orderservice.exception.ProductNotFoundException;
import com.example.orderservice.exception.ProductServiceUnavailableException;
import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class ProductClient {
    private final DiscoveryClient discoveryClient;
    private final RestClient restClient;

    public ProductClient(DiscoveryClient discoveryClient, RestClient.Builder builder) {
        this.discoveryClient = discoveryClient;
        this.restClient = builder.build();
    }

    public BigDecimal getUnitPrice(Long productId) {
        List<ServiceInstance> instances = discoveryClient.getInstances("product-service");
        if (instances.isEmpty()) {
            throw new ProductServiceUnavailableException();
        }

        URI uri = instances.get(0).getUri().resolve("/api/v1/products/" + productId);
        try {
            ProductInfo product = restClient.get().uri(uri).retrieve().body(ProductInfo.class);
            if (product == null || product.price() == null) {
                throw new ProductServiceUnavailableException();
            }
            return product.price();
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ProductNotFoundException(productId);
        } catch (RestClientException ex) {
            throw new ProductServiceUnavailableException();
        }
    }
}
