package com.example.shopflow.features.authentication;

import com.example.shopflow.features.authentication.application.RefreshTokenService;
import com.example.shopflow.features.authentication.domain.RefreshToken;
import com.example.shopflow.features.authentication.infrastructure.RefreshTokenRepository;
import com.example.shopflow.features.user.domain.AppUser;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    private RefreshTokenService refreshTokenService;

    private AppUser activeUser;

    @BeforeEach
    void setUp() {
        refreshTokenService = new RefreshTokenService(refreshTokenRepository);

        activeUser = mock(AppUser.class);

    }

    @Test
    void shouldCreateRefreshTokenAndStoreItsHash() {

        when(activeUser.getActive()).thenReturn(true);

        Instant beforeCreation = Instant.now();

        String rawToken = refreshTokenService.createToken(activeUser);

        Instant afterCreation = Instant.now();

        assertNotNull(rawToken);
        assertFalse(rawToken.isBlank());

        ArgumentCaptor<RefreshToken> captor =
                ArgumentCaptor.forClass(RefreshToken.class);

        verify(refreshTokenRepository).save(captor.capture());

        RefreshToken savedToken = captor.getValue();

        assertEquals(activeUser, savedToken.getUser());

        assertNotEquals(rawToken, savedToken.getTokenHash());

        assertEquals(hashToken(rawToken), savedToken.getTokenHash());

        assertTrue(
                savedToken.getExpiresAt().isAfter(
                        beforeCreation.plus(6, ChronoUnit.DAYS)
                )
        );

        assertTrue(
                savedToken.getExpiresAt().isBefore(
                        afterCreation.plus(8, ChronoUnit.DAYS)
                )
        );
    }

    @Test
    void shouldRejectCreatingTokenForNullUser() {


        assertThrows(
                IllegalArgumentException.class,
                () -> refreshTokenService.createToken(null)
        );

        verify(refreshTokenRepository, never()).save(any());
    }

    @Test
    void shouldRejectCreatingTokenForInactiveUser() {

        when(activeUser.getActive()).thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> refreshTokenService.createToken(activeUser)
        );

        verify(refreshTokenRepository, never()).save(any());
    }

    @Test
    void shouldFindValidRefreshToken() {

        String rawToken = "valid-refresh-token";

        RefreshToken token = createToken(
                rawToken,
                Instant.now().plus(1, ChronoUnit.DAYS),
                true
        );

        when(token.getUser().getActive()).thenReturn(true);

        when(refreshTokenRepository.findByTokenHash(hashToken(rawToken)))
                .thenReturn(Optional.of(token));

        Optional<RefreshToken> result =
                refreshTokenService.findValidToken(rawToken);

        assertTrue(result.isPresent());
        assertEquals(token, result.get());
    }

    @Test
    void shouldReturnEmptyForNullOrBlankToken() {

        assertTrue(refreshTokenService.findValidToken(null).isEmpty());

        assertTrue(refreshTokenService.findValidToken("").isEmpty());

        assertTrue(refreshTokenService.findValidToken("   ").isEmpty());

        verify(refreshTokenRepository, never()).findByTokenHash(anyString());
    }

    @Test
    void shouldReturnEmptyWhenTokenDoesNotExist() {

        when(refreshTokenRepository.findByTokenHash(hashToken("unknown-token")))
                .thenReturn(Optional.empty());

        assertTrue(
                refreshTokenService.findValidToken("unknown-token").isEmpty()
        );
    }

    @Test
    void shouldRejectRevokedToken() {

        String rawToken = "revoked-token";

        RefreshToken token = createToken(
                rawToken,
                Instant.now().plus(1, ChronoUnit.DAYS),
                true
        );

        token.revoke();

        when(refreshTokenRepository.findByTokenHash(hashToken(rawToken)))
                .thenReturn(Optional.of(token));

        assertTrue(refreshTokenService.findValidToken(rawToken).isEmpty());
    }

    @Test
    void shouldRejectExpiredToken() {

        String rawToken = "expired-token";

        RefreshToken token = createToken(
                rawToken,
                Instant.now().minus(1, ChronoUnit.DAYS),
                true
        );

        when(refreshTokenRepository.findByTokenHash(hashToken(rawToken)))
                .thenReturn(Optional.of(token));

        assertTrue(refreshTokenService.findValidToken(rawToken).isEmpty());
    }

    @Test
    void shouldRejectTokenWhenUserIsInactive() {

        String rawToken = "inactive-user-token";

        RefreshToken token = createToken(
                rawToken,
                Instant.now().plus(1, ChronoUnit.DAYS),
                false
        );

        when(refreshTokenRepository.findByTokenHash(hashToken(rawToken)))
                .thenReturn(Optional.of(token));

        assertTrue(refreshTokenService.findValidToken(rawToken).isEmpty());
    }

    @Test
    void shouldRevokeValidToken() {

        String rawToken = "token-to-revoke";

        RefreshToken token = createToken(
                rawToken,
                Instant.now().plus(1, ChronoUnit.DAYS),
                true
        );


        when(refreshTokenRepository.findByTokenHash(hashToken(rawToken)))
                .thenReturn(Optional.of(token));

        refreshTokenService.revokeToken(rawToken);

        assertTrue(token.isRevoked());

        verify(refreshTokenRepository).save(token);
    }

    @Test
    void shouldNotSaveAnythingWhenRevokingUnknownToken() {

        when(refreshTokenRepository.findByTokenHash(hashToken("unknown-token")))
                .thenReturn(Optional.empty());

        refreshTokenService.revokeToken("unknown-token");

        verify(refreshTokenRepository, never()).save(any());
    }

    private RefreshToken createToken(
            String rawToken,
            Instant expiresAt,
            boolean userActive
    ) {

        AppUser user = mock(AppUser.class);

        RefreshToken token = new RefreshToken(
                user,hashToken(rawToken),expiresAt
        );

        if (!userActive){
            when(user.getActive()).thenReturn(false);
        }

        return token;
    }

    private String hashToken(String rawToken) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hashBytes);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }
}