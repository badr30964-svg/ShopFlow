package com.example.shopflow.features.authentication;

import com.example.shopflow.features.authentication.application.AuthenticationService;
import com.example.shopflow.features.authentication.application.InvalidRefreshTokenException;
import com.example.shopflow.features.authentication.application.JwtService;
import com.example.shopflow.features.authentication.application.RefreshTokenService;
import com.example.shopflow.features.authentication.domain.RefreshToken;
import com.example.shopflow.features.authentication.presentation.dto.LoginRequest;
import com.example.shopflow.features.authentication.presentation.dto.LoginResponse;
import com.example.shopflow.features.user.domain.AppUser;
import com.example.shopflow.features.user.domain.Role;
import com.example.shopflow.features.user.infrastructure.AppUserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private RefreshTokenService refreshTokenService;

    private AuthenticationService authenticationService;

    private AppUser activeUser;

    @BeforeEach
    void setUp() {
        authenticationService = new AuthenticationService(
                appUserRepository,
                passwordEncoder,
                jwtService,
                refreshTokenService
        );

        activeUser = new AppUser(
                "Ahmed Badr",
                "ahmed@example.com",
                "hashed-password",
                Role.MANAGER
        );
    }

    @Test
    void shouldLoginSuccessfully() {

        LoginRequest request = new LoginRequest(
                "ahmed@example.com",
                "correct-password"
        );

        when(appUserRepository.findByEmail("ahmed@example.com"))
                .thenReturn(Optional.of(activeUser));

        when(passwordEncoder.matches(
                "correct-password",
                "hashed-password"
        )).thenReturn(true);

        when(jwtService.generateAccessToken(activeUser))
                .thenReturn("access-token");

        when(refreshTokenService.createToken(activeUser))
                .thenReturn("refresh-token");

        LoginResponse response = authenticationService.login(request);

        assertNotNull(response);
        assertEquals("access-token", response.accessToken());
        assertEquals("refresh-token", response.refreshToken());
        assertEquals("Bearer", response.tokenType());

        assertNotNull(response.user());
        assertEquals("Ahmed Badr", response.user().fullName());
        assertEquals("ahmed@example.com", response.user().email());
        assertEquals(Role.MANAGER, response.user().role());

        verify(jwtService).generateAccessToken(activeUser);
        verify(refreshTokenService).createToken(activeUser);
    }

    @Test
    void shouldRejectLoginWhenEmailDoesNotExist() {

        LoginRequest request = new LoginRequest(
                "unknown@example.com",
                "correct-password"
        );

        when(appUserRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                BadCredentialsException.class,
                () -> authenticationService.login(request)
        );

        verifyNoInteractions(passwordEncoder);
        verifyNoInteractions(jwtService);
        verifyNoInteractions(refreshTokenService);
    }

    @Test
    void shouldRejectLoginWhenPasswordIsIncorrect() {

        LoginRequest request = new LoginRequest(
                "ahmed@example.com",
                "wrong-password"
        );

        when(appUserRepository.findByEmail("ahmed@example.com"))
                .thenReturn(Optional.of(activeUser));

        when(passwordEncoder.matches(
                "wrong-password",
                "hashed-password"
        )).thenReturn(false);

        assertThrows(
                BadCredentialsException.class,
                () -> authenticationService.login(request)
        );

        verifyNoInteractions(jwtService);
        verifyNoInteractions(refreshTokenService);
    }

    @Test
    void shouldRejectLoginWhenUserIsInactive() {

        AppUser inactiveUser = mock(AppUser.class);

        when(inactiveUser.getActive()).thenReturn(false);

        LoginRequest request = new LoginRequest(
                "inactive@example.com",
                "correct-password"
        );

        when(appUserRepository.findByEmail("inactive@example.com"))
                .thenReturn(Optional.of(inactiveUser));

        assertThrows(
                BadCredentialsException.class,
                () -> authenticationService.login(request)
        );

        verifyNoInteractions(passwordEncoder);
        verifyNoInteractions(jwtService);
        verifyNoInteractions(refreshTokenService);
    }

    @Test
    void shouldTrimEmailBeforeSearching() {

        LoginRequest request = new LoginRequest(
                "  ahmed@example.com  ",
                "correct-password"
        );

        when(appUserRepository.findByEmail("ahmed@example.com"))
                .thenReturn(Optional.of(activeUser));

        when(passwordEncoder.matches(
                "correct-password",
                "hashed-password"
        )).thenReturn(true);

        when(jwtService.generateAccessToken(activeUser))
                .thenReturn("access-token");

        when(refreshTokenService.createToken(activeUser))
                .thenReturn("refresh-token");

        LoginResponse response = authenticationService.login(request);

        assertNotNull(response);

        verify(appUserRepository).findByEmail("ahmed@example.com");
    }

    @Test
    void shouldRefreshAccessTokenSuccessfully() {

        RefreshToken refreshToken = mock(RefreshToken.class);

        when(refreshTokenService.findValidToken("valid-refresh-token"))
                .thenReturn(Optional.of(refreshToken));

        when(refreshToken.getUser()).thenReturn(activeUser);

        when(jwtService.generateAccessToken(activeUser))
                .thenReturn("new-access-token");

        LoginResponse response =
                authenticationService.refresh("valid-refresh-token");

        assertNotNull(response);
        assertEquals("new-access-token", response.accessToken());
        assertEquals("valid-refresh-token", response.refreshToken());
        assertEquals("Bearer", response.tokenType());

        assertNotNull(response.user());
        assertEquals("Ahmed Badr", response.user().fullName());
        assertEquals("ahmed@example.com", response.user().email());
        assertEquals(Role.MANAGER, response.user().role());

        verify(refreshTokenService).findValidToken("valid-refresh-token");
        verify(jwtService).generateAccessToken(activeUser);
        verify(refreshTokenService, never()).createToken(any());
    }

    @Test
    void shouldRejectRefreshWhenTokenIsInvalid() {

        when(refreshTokenService.findValidToken("invalid-refresh-token"))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidRefreshTokenException.class,
                () -> authenticationService.refresh("invalid-refresh-token")
        );

        verifyNoInteractions(jwtService);
    }

    @Test
    void shouldRejectRefreshWhenUserIsInactive() {

        when(refreshTokenService.findValidToken("inactive-refresh-token"))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidRefreshTokenException.class,
                () -> authenticationService.refresh("inactive-refresh-token")
        );

        verifyNoInteractions(jwtService);
    }

    @Test
    void shouldLogoutSuccessfully(){
        String refreshToken = "valid-refresh-token";

        authenticationService.logout(refreshToken);
        verify(refreshTokenService).revokeToken(refreshToken);
    }

    @Test
    void shouldNotGenerateNewTokenLoggingOut(){
        authenticationService.logout("valid-refresh-token");

        verifyNoInteractions(
                appUserRepository,
                passwordEncoder,
                jwtService
        );
        verify(refreshTokenService).revokeToken("valid-refresh-token");
    }
}
