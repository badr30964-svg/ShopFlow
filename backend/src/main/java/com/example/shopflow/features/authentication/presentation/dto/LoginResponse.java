package com.example.shopflow.features.authentication.presentation.dto;

public record LoginResponse (
        String accessToken,
        String refreshToken,
        String tokenType,
        AuthenticatedUserResponse user
){

}
