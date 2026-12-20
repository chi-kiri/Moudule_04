package com.example.pharmacyservice.config;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class WarehouseCircuitLogger {
    private static final Logger log = LoggerFactory.getLogger(WarehouseCircuitLogger.class);

    public WarehouseCircuitLogger(CircuitBreakerRegistry registry) {
        registry.circuitBreaker("warehouseCB").getEventPublisher().onStateTransition(event ->
            log.info("warehouseCB: {} -> {}", event.getStateTransition().getFromState(),
                event.getStateTransition().getToState()));
    }
}
