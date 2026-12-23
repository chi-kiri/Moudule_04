package com.example.inventoryservice;

import com.example.inventoryservice.event.OrderEvent;
import com.example.inventoryservice.service.InventoryService;
import java.time.Instant;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@SpringBootTest(properties = "spring.kafka.listener.auto-startup=false")
class InventoryServiceTest {
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16.6");

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry properties) {
        properties.add("spring.datasource.url", postgres::getJdbcUrl);
        properties.add("spring.datasource.username", postgres::getUsername);
        properties.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired InventoryService service;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void resetDatabase() {
        jdbc.update("DELETE FROM orders");
        jdbc.update("UPDATE medicines SET stock = 100 WHERE id = 1");
    }

    @Test
    void savesOrderAndDecreasesStockTogether() {
        assertTrue(service.process(event("order-1", 2)));
        assertEquals(98, stock());
        assertEquals(1L, orderCount());
    }

    @Test
    void repeatedEventDoesNotDecreaseStockAgain() {
        var event = event("same-order", 3);
        assertTrue(service.process(event));
        assertFalse(service.process(event));
        assertEquals(97, stock());
        assertEquals(1L, orderCount());
    }

    @Test
    void insufficientStockRollsBackOrderInsert() {
        assertThrows(IllegalStateException.class, () -> service.process(event("too-large", 101)));
        assertEquals(100, stock());
        assertEquals(0L, orderCount());
    }

    @Test
    void concurrentDuplicateIsAppliedOnlyOnce() throws Exception {
        var event = event("concurrent-order", 4);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(() -> service.process(event));
            var second = executor.submit(() -> service.process(event));
            assertNotEquals(first.get(), second.get());
        }
        assertEquals(96, stock());
        assertEquals(1L, orderCount());
    }

    private OrderEvent event(String id, int quantity) {
        return new OrderEvent(id, 1L, quantity, Instant.parse("2026-12-23T10:00:00Z"));
    }

    private int stock() {
        return jdbc.queryForObject("SELECT stock FROM medicines WHERE id = 1", Integer.class);
    }

    private long orderCount() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM orders", Long.class);
    }
}
