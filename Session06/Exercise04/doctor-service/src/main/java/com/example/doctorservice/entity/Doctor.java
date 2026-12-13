package com.example.doctorservice.entity;

import jakarta.persistence.*;
import java.lang.Boolean;

@Entity
@Table(name = "doctors")
public class Doctor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    private String specialization;
    private Integer experienceYears;
    private String email;
    private Boolean status;

    protected Doctor() {
    }

    public Doctor(String name, String specialization, Integer experienceYears, String email, Boolean status) {
        this.name = name;
        this.specialization = specialization;
        this.experienceYears = experienceYears;
        this.email = email;
        this.status = status;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getSpecialization() { return specialization; }
    public Integer getExperienceYears() { return experienceYears; }
    public String getEmail() { return email; }
    public Boolean getStatus() { return status; }
}
