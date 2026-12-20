package com.example.doctorservice.controller;

import com.example.doctorservice.config.DoctorSearchLimit;
import com.example.doctorservice.exception.GlobalExceptionHandler;
import com.example.doctorservice.service.DoctorService;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = DoctorRateLimiterTest.TestApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.MOCK,
    properties = "eureka.client.enabled=false")
class DoctorRateLimiterTest {
    @Autowired DoctorController controller;
    @Autowired DoctorService service;
    @Autowired RateLimiterRegistry registry;
    MockMvc mvc;

    @BeforeEach
    void setUp() {
        reset(service);
        when(service.search(anyString())).thenReturn(List.of());
        mvc = MockMvcBuilders.standaloneSetup(controller)
            .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @Test
    void sixthRequestIs429BeforeItReachesDatabaseAndOtherIpStillWorks() throws Exception {
        String ip = "192.0.2.10";
        String limiterName = "searchDoctorLimit:ip:" + ip;
        var config = registry.rateLimiter("searchDoctorLimit").getRateLimiterConfig();
        assertEquals(5, config.getLimitForPeriod());
        assertEquals(Duration.ofSeconds(10), config.getLimitRefreshPeriod());
        assertEquals(Duration.ZERO, config.getTimeoutDuration());

        // Chu kỳ dài trong test giúp 6 request luôn thuộc cùng một chu kỳ.
        registry.rateLimiter(limiterName,
            io.github.resilience4j.ratelimiter.RateLimiterConfig.from(config)
                .limitRefreshPeriod(Duration.ofHours(1)).build());
        for (int i = 0; i < 5; i++) {
            mvc.perform(get("/api/v1/doctors/search").param("name", "huong")
                    .with(request -> { request.setRemoteAddr(ip); return request; }))
                .andExpect(status().isOk());
        }

        mvc.perform(get("/api/v1/doctors/search").param("name", "huong")
                .with(request -> { request.setRemoteAddr(ip); return request; }))
            .andExpect(status().isTooManyRequests())
            .andExpect(jsonPath("$.status").value(429))
            .andExpect(jsonPath("$.error").value("Too Many Requests"))
            .andExpect(jsonPath("$.timestamp").exists());
        verify(service, times(5)).search("huong");

        mvc.perform(get("/api/v1/doctors/search").param("name", "huong")
                .with(request -> { request.setRemoteAddr("192.0.2.11"); return request; }))
            .andExpect(status().isOk());
        verify(service, times(6)).search("huong");
    }

    @Test
    void authenticatedUserKeepsSameLimitAcrossDifferentIps() throws Exception {
        var config = registry.rateLimiter("searchDoctorLimit").getRateLimiterConfig();
        registry.rateLimiter("searchDoctorLimit:user:hung",
            io.github.resilience4j.ratelimiter.RateLimiterConfig.from(config)
                .limitRefreshPeriod(Duration.ofHours(1)).build());
        for (int i = 0; i < 5; i++) {
            mvc.perform(get("/api/v1/doctors/search").principal(() -> "hung"))
                .andExpect(status().isOk());
        }
        mvc.perform(get("/api/v1/doctors/search").principal(() -> "hung")
                .with(request -> { request.setRemoteAddr("192.0.2.12"); return request; }))
            .andExpect(status().isTooManyRequests());
        mvc.perform(get("/api/v1/doctors/search").principal(() -> "another-user"))
            .andExpect(status().isOk());
    }

    @Configuration
    @EnableAutoConfiguration(exclude = {DataSourceAutoConfiguration.class,
        HibernateJpaAutoConfiguration.class, JpaRepositoriesAutoConfiguration.class})
    @Import({DoctorController.class, DoctorSearchLimit.class})
    static class TestApplication {
        @Bean
        DoctorService doctorService() {
            return mock(DoctorService.class);
        }
    }
}
