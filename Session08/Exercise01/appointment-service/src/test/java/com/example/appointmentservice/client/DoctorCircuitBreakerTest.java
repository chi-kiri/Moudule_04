package com.example.appointmentservice.client;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest(classes = DoctorCircuitBreakerTest.TestApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.NONE,
    properties = "eureka.client.enabled=false")
class DoctorCircuitBreakerTest {
    @Autowired MedicalResourceClient client;
    @Autowired RestTemplate template;
    @Autowired CircuitBreakerRegistry registry;

    @BeforeEach
    void resetState() {
        reset(template);
        registry.circuitBreaker("doctorServiceCB").reset();
    }

    @Test
    void fiveFailuresOpenCircuitAndSixthCallDoesNotReachDoctor() {
        when(template.getForEntity("http://doctor-service/api/v1/doctors/{id}", Void.class, 1L))
            .thenThrow(new ResourceAccessException("Connection refused"));

        for (int i = 0; i < 5; i++) {
            assertThrows(ResourceAccessException.class, () -> client.checkDoctor(1L));
        }
        assertEquals(CircuitBreaker.State.OPEN,
            registry.circuitBreaker("doctorServiceCB").getState());

        assertThrows(CallNotPermittedException.class, () -> client.checkDoctor(1L));
        verify(template, times(5))
            .getForEntity("http://doctor-service/api/v1/doctors/{id}", Void.class, 1L);
    }

    @Test
    void missingDoctorDoesNotOpenCircuit() {
        when(template.getForEntity("http://doctor-service/api/v1/doctors/{id}", Void.class, 99L))
            .thenThrow(HttpClientErrorException.create(HttpStatus.NOT_FOUND,
                "Not Found", HttpHeaders.EMPTY, new byte[0], null));
        for (int i = 0; i < 5; i++) {
            assertThrows(HttpClientErrorException.NotFound.class, () -> client.checkDoctor(99L));
        }
        assertEquals(CircuitBreaker.State.CLOSED,
            registry.circuitBreaker("doctorServiceCB").getState());
    }

    @Configuration
    @EnableAutoConfiguration(exclude = {DataSourceAutoConfiguration.class,
        HibernateJpaAutoConfiguration.class, JpaRepositoriesAutoConfiguration.class})
    @Import(MedicalResourceClient.class)
    static class TestApplication {
        @Bean
        @LoadBalanced
        RestTemplate restTemplate() {
            return mock(RestTemplate.class);
        }
    }
}
