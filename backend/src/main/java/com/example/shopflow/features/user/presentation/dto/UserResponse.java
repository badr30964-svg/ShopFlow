package com.example.shopflow.features.user.presentation.dto;

import com.example.shopflow.features.user.domain.AppUser;
import com.example.shopflow.features.user.domain.Role;

import java.time.Instant;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        Role role,
        boolean active,
        Instant createdAt
) {

    public static UserResponse from(AppUser user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                Boolean.TRUE.equals(user.getActive()),
                user.getCreatedAt()
        );
    }
}
