package com.example.orderservice.client;

import com.example.orderservice.exception.ProductServiceUnavailableException;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.client.DefaultServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class ProductClientTest {
    @Test
    void callsDiscoveredProductInstanceOnPort9090() {
        DiscoveryClient discovery = mock(DiscoveryClient.class);
        when(discovery.getInstances("product-service")).thenReturn(List.of(
            new DefaultServiceInstance("p-1", "product-service", "localhost", 9090, false)));
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://localhost:9090/api/v1/products/7"))
            .andRespond(withSuccess(
                "{\"id\":7,\"name\":\"Bàn phím\",\"price\":125000.00,\"stockQuantity\":5}",
                MediaType.APPLICATION_JSON));

        BigDecimal price = new ProductClient(discovery, builder).getUnitPrice(7L);

        assertEquals(0, price.compareTo(new BigDecimal("125000.00")));
        server.verify();
    }

    @Test
    void noInstanceReturnsServiceUnavailable() {
        DiscoveryClient discovery = mock(DiscoveryClient.class);
        when(discovery.getInstances("product-service")).thenReturn(List.of());

        assertThrows(ProductServiceUnavailableException.class,
            () -> new ProductClient(discovery, RestClient.builder()).getUnitPrice(7L));
    }
}
