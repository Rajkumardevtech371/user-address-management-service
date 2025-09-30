package com.example.userDirectoryManagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.List;
public record UserDto(
        Long id,

        @NotBlank(message = "Username is required")
        String username,

        @NotBlank(message = "Full name is required")
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email should be valid")
        String email,

        Boolean active,
        List<AddressDto> addresses
) {}
