package com.example.shopflow.features.authentication.presentation.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest (
        @NotBlank(message = "Refresh token is required")
        String refreshToken
){
}
