package com.example.shopflow.features.settings.presentation;

import com.example.shopflow.features.settings.application.SettingsService;
import com.example.shopflow.features.settings.presentation.dto.SettingResponse;
import com.example.shopflow.features.settings.presentation.dto.UpdateSettingRequest;
import com.example.shopflow.shared.response.ApiResponse;
import com.example.shopflow.shared.security.CurrentUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/settings")
@PreAuthorize("hasRole('MANAGER')")
public class SettingsController {

    private final SettingsService settingsService;
    private final CurrentUserService currentUserService;

    public SettingsController(
            SettingsService settingsService,
            CurrentUserService currentUserService
    ) {
        this.settingsService = settingsService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<SettingResponse>>> getSettings(
            HttpServletRequest httpRequest
    ) {
        ApiResponse<List<SettingResponse>> response = new ApiResponse<>(
                true,
                "Settings retrieved successfully",
                settingsService.getSettings(),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{key}")
    public ResponseEntity<ApiResponse<SettingResponse>> updateSetting(
            @PathVariable String key,
            @Valid @RequestBody UpdateSettingRequest request,
            @AuthenticationPrincipal Jwt jwt,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<SettingResponse> response = new ApiResponse<>(
                true,
                "Setting updated successfully",
                settingsService.updateSetting(
                        key,
                        request.value(),
                        currentUserService.require(jwt)
                ),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }
}
