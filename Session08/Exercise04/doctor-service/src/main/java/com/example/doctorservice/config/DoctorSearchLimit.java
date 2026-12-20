package com.example.doctorservice.config;

import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component("doctorSearchLimit")
public class DoctorSearchLimit {
    private final RateLimiterRegistry registry;

    public DoctorSearchLimit(RateLimiterRegistry registry) {
        this.registry = registry;
    }

    public String name() {
        HttpServletRequest request = ((ServletRequestAttributes)
            RequestContextHolder.currentRequestAttributes()).getRequest();
        String caller = request.getUserPrincipal() == null
            ? "ip:" + request.getRemoteAddr()
            : "user:" + request.getUserPrincipal().getName();
        String name = "searchDoctorLimit:" + caller;
        // Mỗi người có bộ đếm riêng, dùng chung cấu hình searchDoctorLimit.
        var config = registry.rateLimiter("searchDoctorLimit").getRateLimiterConfig();
        registry.rateLimiter(name, config);
        return name;
    }
}
