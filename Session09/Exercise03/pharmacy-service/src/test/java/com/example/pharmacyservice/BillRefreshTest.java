package com.example.pharmacyservice;

import com.example.pharmacyservice.dto.BillRequestDTO;
import com.example.pharmacyservice.dto.BillResponseDTO;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {"spring.config.import=", "spring.cloud.config.enabled=false",
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration",
        "app.branch-name=Test branch", "app.hotline=1900xxxx",
        "warehouse.base-url=http://localhost:8082", "warehouse.connect-timeout=1s",
        "warehouse.read-timeout=2s"})
class BillRefreshTest {
    private static final AtomicReference<String> VAT = new AtomicReference<>("5");
    @Autowired TestRestTemplate http;
    @Autowired ConfigurableApplicationContext context;
    @MockBean JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void configuration(DynamicPropertyRegistry registry) {
        registry.add("pharmacy.vat-rate", VAT::get);
    }

    @Test
    void newVatIsAppliedAfterRefreshWithoutRestart() {
        long startupDate = context.getStartupDate();
        var bill = new BillRequestDTO(new BigDecimal("100000"));
        var before = http.postForEntity("/api/v1/bill", bill, BillResponseDTO.class);
        assertEquals(HttpStatus.OK, before.getStatusCode());
        assertEquals(0, new BigDecimal("105000").compareTo(before.getBody().totalAmount()));

        VAT.set("10");
        var cached = http.postForObject("/api/v1/bill", bill, BillResponseDTO.class);
        assertEquals(0, new BigDecimal("105000").compareTo(cached.totalAmount()));

        var refresh = http.postForEntity("/actuator/refresh", null, String.class);
        assertEquals(HttpStatus.OK, refresh.getStatusCode());
        var updated = http.postForObject("/api/v1/bill", bill, BillResponseDTO.class);
        assertEquals(0, new BigDecimal("10").compareTo(updated.vatRate()));
        assertEquals(0, new BigDecimal("110000").compareTo(updated.totalAmount()));
        assertEquals(startupDate, context.getStartupDate());
        assertTrue(context.isActive());
    }

    @Test
    void negativeMedicineTotalIsRejected() {
        var response = http.postForEntity("/api/v1/bill",
            new BillRequestDTO(new BigDecimal("-100")), String.class);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
