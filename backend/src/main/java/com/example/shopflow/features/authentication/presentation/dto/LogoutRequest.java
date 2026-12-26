package com.example.shopflow.features.authentication.presentation.dto;

import jakarta.validation.constraints.NotBlank;

public record LogoutRequest (

    @NotBlank(message = "Refresh token is required")
    String refreshToken

){}
