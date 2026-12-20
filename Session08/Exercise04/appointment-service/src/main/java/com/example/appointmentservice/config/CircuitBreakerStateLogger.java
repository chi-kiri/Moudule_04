package com.example.appointmentservice.config;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class CircuitBreakerStateLogger {
    private static final Logger log = LoggerFactory.getLogger(CircuitBreakerStateLogger.class);

    public CircuitBreakerStateLogger(CircuitBreakerRegistry registry) {
        registry.circuitBreaker("doctorServiceCB").getEventPublisher().onStateTransition(event ->
            log.info("CircuitBreaker '{}' changed state from {} to {}", event.getCircuitBreakerName(),
                event.getStateTransition().getFromState(), event.getStateTransition().getToState()));
    }
}
