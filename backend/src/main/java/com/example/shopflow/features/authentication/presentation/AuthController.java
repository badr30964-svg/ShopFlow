package com.example.shopflow.features.authentication.presentation;

import com.example.shopflow.features.authentication.application.AuthenticationService;
import com.example.shopflow.features.authentication.presentation.dto.LoginRequest;
import com.example.shopflow.features.authentication.presentation.dto.LoginResponse;
//import com.example.shopflow.features.authentication.presentation.dto.LogoutRequest;
import com.example.shopflow.features.authentication.presentation.dto.RefreshTokenRequest;
import com.example.shopflow.shared.response.ApiResponse;
import com.example.shopflow.features.authentication.presentation.dto.LogoutRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthenticationService authenticationService;

    public AuthController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest
    ) {
        LoginResponse loginResponse =
                authenticationService.login(request);

        ApiResponse<LoginResponse> response = new ApiResponse<>(
                true,
                "Login successful",
                loginResponse,
                Instant.now(),
                httpRequest.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<LoginResponse>> refresh(
            @Valid @RequestBody RefreshTokenRequest request,
            HttpServletRequest httpRequest
    ) {
        LoginResponse refreshResponse =
                authenticationService.refresh(request.refreshToken());

        ApiResponse<LoginResponse> response = new ApiResponse<>(
                true,
                "Token refreshed successfully",
                refreshResponse,
                Instant.now(),
                httpRequest.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @Valid @RequestBody LogoutRequest request,
            HttpServletRequest httpRequest) {

        authenticationService.logout(request.refreshToken());

        ApiResponse<Void> response = new ApiResponse<>(
                true,
                "Logout successful",
                null,
                Instant.now(),
                httpRequest.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}