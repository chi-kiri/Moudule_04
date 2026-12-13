package com.example.apigateway.filter;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResponseHeaderFilterTest {
    @Test
    void addsHeaderBeforeSuccessfulResponseIsCommitted() {
        verifyHeader(HttpStatus.OK);
    }

    @Test
    void addsHeaderBeforeErrorResponseIsCommitted() {
        verifyHeader(HttpStatus.BAD_REQUEST);
    }

    private void verifyHeader(HttpStatus status) {
        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/v1/customers/1"));
        new ResponseHeaderFilter().filter(exchange, next -> {
            next.getResponse().setStatusCode(status);
            return next.getResponse().setComplete();
        }).block();

        assertTrue(exchange.getResponse().isCommitted());
        assertEquals(status, exchange.getResponse().getStatusCode());
        assertEquals("Api-Gateway-System",
            exchange.getResponse().getHeaders().getFirst("X-System-Name"));
        assertEquals(1, exchange.getResponse().getHeaders().get("X-System-Name").size());
    }
}
