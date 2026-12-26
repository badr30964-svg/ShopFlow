package com.example.shopflow.shared.security;

import com.example.shopflow.features.user.domain.AppUser;
import com.example.shopflow.features.user.infrastructure.AppUserRepository;
import com.example.shopflow.shared.exception.UnauthorizedAccessException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserService {

    private final AppUserRepository appUserRepository;

    public CurrentUserService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    public AppUser require(Jwt jwt) {
        if (jwt == null) {
            throw new UnauthorizedAccessException("Authentication is required");
        }
        Long userId = parseUserId(jwt.getSubject());
        return appUserRepository.findById(userId)
                .filter(user -> Boolean.TRUE.equals(user.getActive()))
                .orElseThrow(() -> new UnauthorizedAccessException(
                        "Authenticated user is missing or inactive"
                ));
    }

    public Long requireId(Jwt jwt) {
        return require(jwt).getId();
    }

    private Long parseUserId(String subject) {
        try {
            return Long.valueOf(subject);
        } catch (NumberFormatException exception) {
            throw new UnauthorizedAccessException("Authenticated user is invalid");
        }
    }
}
