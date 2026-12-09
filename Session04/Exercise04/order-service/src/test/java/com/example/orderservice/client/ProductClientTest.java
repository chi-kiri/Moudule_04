package com.example.orderservice.client;

import com.example.orderservice.exception.ProductServiceUnavailableException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class ProductClientTest {
    @Test
    void usesServiceNameToReadProductPrice() {
        RestTemplate template = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(template).build();
        server.expect(requestTo("http://product-service/api/v1/products/7"))
            .andRespond(withSuccess(
                "{\"id\":7,\"name\":\"Bàn phím\",\"price\":125000.00,\"stockQuantity\":5}",
                MediaType.APPLICATION_JSON));

        BigDecimal price = new ProductClient(template).getUnitPrice(7L);

        assertEquals(0, price.compareTo(new BigDecimal("125000.00")));
        server.verify();
    }

    @Test
    void unavailableProductServiceBecomes503Exception() {
        RestTemplate template = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(template).build();
        server.expect(requestTo("http://product-service/api/v1/products/7"))
            .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

        assertThrows(ProductServiceUnavailableException.class,
            () -> new ProductClient(template).getUnitPrice(7L));
        server.verify();
    }
}
