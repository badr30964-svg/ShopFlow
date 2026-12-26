package com.example.shopflow.features.user.presentation.dto;

import com.example.shopflow.features.user.domain.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @NotBlank(message = "Full name is required")
        @Size(max = 130, message = "Full name must not exceed 130 characters")
        String fullName,
        Role role
) {
}
