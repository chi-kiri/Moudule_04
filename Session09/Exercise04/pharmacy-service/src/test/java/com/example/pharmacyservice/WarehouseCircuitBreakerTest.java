package com.example.pharmacyservice;

import com.example.pharmacyservice.controller.StockController;
import com.example.pharmacyservice.dto.StockResponseDTO;
import com.example.pharmacyservice.exception.GlobalExceptionHandler;
import com.example.pharmacyservice.service.WarehouseService;
import com.example.pharmacyservice.service.LocalInventoryService;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = WarehouseCircuitBreakerTest.TestApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.NONE,
    properties = {"spring.config.import=", "spring.cloud.config.enabled=false",
        "warehouse.base-url=http://localhost:8082"})
@TestPropertySource(locations = "file:../pharmacy-config-repo/pharmacy-service.properties")
class WarehouseCircuitBreakerTest {
    private static final String URL = "http://localhost:8082/api/v1/medicines/{id}/stock";
    @Autowired WarehouseService service;
    @Autowired RestTemplate template;
    @Autowired CircuitBreakerRegistry registry;

    @BeforeEach
    void resetState() {
        reset(template);
        registry.circuitBreaker("warehouseCB").reset();
    }

    @Test
    void fiveFailuresOpenCircuitAndNextHttpRequestUsesLocalStockWithoutCallingWarehouse() throws Exception {
        var circuit = registry.circuitBreaker("warehouseCB");
        assertEquals(50f, circuit.getCircuitBreakerConfig().getFailureRateThreshold());
        assertEquals(5, circuit.getCircuitBreakerConfig().getMinimumNumberOfCalls());
        when(template.getForObject(URL, StockResponseDTO.class, 1L))
            .thenThrow(new ResourceAccessException("Connection refused"));
        for (int i = 0; i < 5; i++) {
            var fallback = service.checkStock(1L);
            assertEquals("LOCAL", fallback.source());
            assertEquals(12, fallback.stockQuantity());
        }
        assertEquals(CircuitBreaker.State.OPEN, circuit.getState());
        assertEquals("LOCAL", service.checkStock(1L).source());

        var mvc = MockMvcBuilders.standaloneSetup(new StockController(service))
            .setControllerAdvice(new GlobalExceptionHandler()).build();
        mvc.perform(get("/api/v1/medicines/1/stock"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.source").value("LOCAL"))
            .andExpect(jsonPath("$.stockQuantity").value(12))
            .andExpect(jsonPath("$.message").value(
                "Không thể kết nối kho tổng. Hệ thống sẽ sử dụng dữ liệu tồn kho cục bộ để tiếp tục giao dịch"));
        verify(template, times(5)).getForObject(URL, StockResponseDTO.class, 1L);
    }

    @Test
    void halfOpenClosesAfterThreeSuccessfulProbes() {
        var circuit = registry.circuitBreaker("warehouseCB");
        circuit.transitionToOpenState();
        circuit.transitionToHalfOpenState();
        var stock = new StockResponseDTO(1L, "Paracetamol", 100);
        when(template.getForObject(URL, StockResponseDTO.class, 1L)).thenReturn(stock);
        for (int i = 0; i < 3; i++) {
            var result = service.checkStock(1L);
            assertEquals("WAREHOUSE", result.source());
            assertEquals(100, result.stockQuantity());
        }
        assertEquals(CircuitBreaker.State.CLOSED, circuit.getState());
    }

    @Test
    void unknownMedicineDoesNotOpenCircuit() {
        when(template.getForObject(URL, StockResponseDTO.class, 99L))
            .thenThrow(HttpClientErrorException.create(HttpStatus.NOT_FOUND,
                "Not Found", HttpHeaders.EMPTY, new byte[0], null));
        for (int i = 0; i < 5; i++) {
            assertThrows(HttpClientErrorException.NotFound.class, () -> service.checkStock(99L));
        }
        assertEquals(CircuitBreaker.State.CLOSED, registry.circuitBreaker("warehouseCB").getState());
    }

    @Test
    void missingLocalStockReturns503InsteadOfInventingAvailability() throws Exception {
        registry.circuitBreaker("warehouseCB").transitionToOpenState();
        var mvc = MockMvcBuilders.standaloneSetup(new StockController(service))
            .setControllerAdvice(new GlobalExceptionHandler()).build();
        mvc.perform(get("/api/v1/medicines/99/stock"))
            .andExpect(status().isServiceUnavailable())
            .andExpect(jsonPath("$.status").value(503));
        verifyNoInteractions(template);
    }

    @Test
    void healthyWarehouseDoesNotOverwriteIndependentLocalStock() {
        when(template.getForObject(URL, StockResponseDTO.class, 1L))
            .thenReturn(new StockResponseDTO(1L, "Paracetamol", 100));
        assertEquals(100, service.checkStock(1L).stockQuantity());
        when(template.getForObject(URL, StockResponseDTO.class, 1L))
            .thenThrow(new ResourceAccessException("Connection refused"));
        var local = service.checkStock(1L);
        assertEquals("LOCAL", local.source());
        assertEquals(12, local.stockQuantity());
    }

    @Configuration
    @EnableAutoConfiguration(exclude = DataSourceAutoConfiguration.class)
    @Import({WarehouseService.class, LocalInventoryService.class})
    static class TestApplication {
        @Bean
        RestTemplate warehouseRestTemplate() {
            return mock(RestTemplate.class);
        }
    }
}
