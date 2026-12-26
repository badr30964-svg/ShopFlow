package com.example.shopflow.features.authentication.application;


import com.example.shopflow.features.authentication.domain.RefreshToken;
import com.example.shopflow.features.authentication.infrastructure.RefreshTokenRepository;
import com.example.shopflow.features.user.domain.AppUser;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class RefreshTokenService {

    private static final int TOKEN_SIZE= 32;
    private static final long REFRESH_TOKEN_VALIDITY_DAYS= 7 ;
    private final RefreshTokenRepository refreshTokenRepository ;
    private final SecureRandom secureRandom= new SecureRandom();

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Transactional
    public String createToken(AppUser user){
        if (user == null || !Boolean.TRUE.equals(user.getActive())) {
            throw new IllegalArgumentException(
                    "Cannot create refresh token for an inactive or missing user"
            );
        }
        byte[] randomBytes = new byte[TOKEN_SIZE];
        secureRandom.nextBytes(randomBytes);

        String rawToken= Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        String tokenHash = hashToken(rawToken);
        Instant expiresAt = Instant.now().plus(REFRESH_TOKEN_VALIDITY_DAYS, ChronoUnit.DAYS);
        RefreshToken refreshToken= new RefreshToken(user,tokenHash,expiresAt);

        refreshTokenRepository.save(refreshToken);
        return rawToken;
    }

    @Transactional(readOnly= true)
    public Optional<RefreshToken> findValidToken(String rawToken){
        if (rawToken == null || rawToken.isBlank()) {
            return Optional.empty();
        }
        String tokenHash = hashToken(rawToken);
        return refreshTokenRepository.findByTokenHash(tokenHash)
                .filter(token ->!token.isRevoked())
                .filter(token -> ! token.isExpired())
                .filter(token -> Boolean.TRUE.equals(token.getUser().getActive()));
    }
    @Transactional
    public void revokeToken(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            return;
        }

        String tokenHash = hashToken(rawToken);

        refreshTokenRepository.findByTokenHash(tokenHash)
                .filter(token -> !token.isRevoked())
                .ifPresent(token -> {
                    token.revoke();
                    refreshTokenRepository.save(token);
                });
    }
    private String hashToken(String rawToken){
        try {
            MessageDigest digest= MessageDigest.getInstance("SHA-256");
            byte[] hashBytes= digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );
            return HexFormat.of().formatHex(hashBytes);
        }catch (NoSuchAlgorithmException exception){
            throw new IllegalStateException("SHA-256 algorithm is not available",exception);
        }
    }
}
