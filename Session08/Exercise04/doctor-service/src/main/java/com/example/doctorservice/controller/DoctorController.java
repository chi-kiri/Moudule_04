package com.example.doctorservice.controller;

import com.example.doctorservice.dto.DoctorResponseDTO;
import com.example.doctorservice.service.DoctorService;
import java.util.List;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/doctors")
public class DoctorController {
    private final DoctorService service;

    public DoctorController(DoctorService service) {
        this.service = service;
    }

    @GetMapping
    public List<DoctorResponseDTO> findAll() {
        return service.findAll();
    }

    @GetMapping("/search")
    @RateLimiter(name = "@doctorSearchLimit.name()")
    public List<DoctorResponseDTO> search(@RequestParam(defaultValue = "") String name) {
        return service.search(name);
    }

    @GetMapping("/{id}")
    public DoctorResponseDTO findById(@PathVariable Long id) {
        return service.findById(id);
    }
}
