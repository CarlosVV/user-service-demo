package com.example.microservice.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserRequest (
        @NotBlank(message="username is required") String username,
        @NotBlank(message="password is required") String password,
        @Email(message="invalid email format") String email,
        @NotBlank(message="phone is required") String phone
){}