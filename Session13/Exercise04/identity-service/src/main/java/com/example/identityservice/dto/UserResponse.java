package com.example.identityservice.dto;

import java.util.UUID;

public record UserResponse(UUID id, String username, String role) {}
