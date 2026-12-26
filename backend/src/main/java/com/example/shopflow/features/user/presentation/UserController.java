package com.example.shopflow.features.user.presentation;

import com.example.shopflow.features.user.application.UserService;
import com.example.shopflow.features.user.presentation.dto.ChangePasswordRequest;
import com.example.shopflow.features.user.presentation.dto.CreateUserRequest;
import com.example.shopflow.features.user.presentation.dto.UpdateUserRequest;
import com.example.shopflow.features.user.presentation.dto.UpdateUserStatusRequest;
import com.example.shopflow.features.user.presentation.dto.UserResponse;
import com.example.shopflow.shared.response.ApiResponse;
import com.example.shopflow.shared.response.PageResponse;
import com.example.shopflow.shared.security.CurrentUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/users")
@Validated
@PreAuthorize("hasRole('MANAGER')")
public class UserController {

    private final UserService userService;
    private final CurrentUserService currentUserService;

    public UserController(
            UserService userService,
            CurrentUserService currentUserService
    ) {
        this.userService = userService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> getUsers(
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Page index must not be negative")
            int page,
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "Page size must be at least 1")
            @Max(value = 100, message = "Page size must not exceed 100")
            int size,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<PageResponse<UserResponse>> response = new ApiResponse<>(
                true,
                "Users retrieved successfully",
                userService.getUsers(page, size),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUser(
            @PathVariable Long id,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<UserResponse> response = new ApiResponse<>(
                true,
                "User retrieved successfully",
                userService.getUser(id),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @Valid @RequestBody CreateUserRequest request,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<UserResponse> response = new ApiResponse<>(
                true,
                "User created successfully",
                userService.createUser(request),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<UserResponse> response = new ApiResponse<>(
                true,
                "User updated successfully",
                userService.updateUser(id, request),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<UserResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserStatusRequest request,
            @AuthenticationPrincipal Jwt jwt,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<UserResponse> response = new ApiResponse<>(
                true,
                "User status updated successfully",
                userService.updateStatus(id, request, currentUserService.requireId(jwt)),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @PathVariable Long id,
            @Valid @RequestBody ChangePasswordRequest request,
            HttpServletRequest httpRequest
    ) {
        userService.changePassword(id, request);
        ApiResponse<Void> response = new ApiResponse<>(
                true,
                "Password changed successfully",
                null,
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }
}
