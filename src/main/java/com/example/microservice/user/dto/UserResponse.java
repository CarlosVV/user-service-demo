package com.example.microservice.user.dto;

public record UserResponse (
        Long id,
        String username,
        String email,
        String phone
){}