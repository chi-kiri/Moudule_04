package com.example.pharmacyservice;

import com.example.pharmacyservice.controller.StockController;
import com.example.pharmacyservice.dto.StockResponseDTO;
import com.example.pharmacyservice.exception.GlobalExceptionHandler;
import com.example.pharmacyservice.service.WarehouseService;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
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
    void fiveFailuresOpenCircuitAndNextHttpRequestReturns503WithoutCallingWarehouse() throws Exception {
        var circuit = registry.circuitBreaker("warehouseCB");
        assertEquals(50f, circuit.getCircuitBreakerConfig().getFailureRateThreshold());
        assertEquals(5, circuit.getCircuitBreakerConfig().getMinimumNumberOfCalls());
        when(template.getForObject(URL, StockResponseDTO.class, 1L))
            .thenThrow(new ResourceAccessException("Connection refused"));
        for (int i = 0; i < 5; i++) {
            assertThrows(ResourceAccessException.class, () -> service.checkStock(1L));
        }
        assertEquals(CircuitBreaker.State.OPEN, circuit.getState());
        assertThrows(CallNotPermittedException.class, () -> service.checkStock(1L));

        var mvc = MockMvcBuilders.standaloneSetup(new StockController(service))
            .setControllerAdvice(new GlobalExceptionHandler()).build();
        mvc.perform(get("/api/v1/medicines/1/stock"))
            .andExpect(status().isServiceUnavailable())
            .andExpect(jsonPath("$.status").value(503))
            .andExpect(jsonPath("$.error").value("Service Unavailable"));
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
            assertEquals(stock, service.checkStock(1L));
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

    @Configuration
    @EnableAutoConfiguration(exclude = DataSourceAutoConfiguration.class)
    @Import(WarehouseService.class)
    static class TestApplication {
        @Bean
        RestTemplate warehouseRestTemplate() {
            return mock(RestTemplate.class);
        }
    }
}
