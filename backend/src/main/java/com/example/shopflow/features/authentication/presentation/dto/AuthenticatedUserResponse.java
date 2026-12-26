package com.example.shopflow.features.authentication.presentation.dto;

import com.example.shopflow.features.user.domain.Role;

public record AuthenticatedUserResponse(
        Long id,
        String fullName,
        String email,
        Role role
        ){
}
