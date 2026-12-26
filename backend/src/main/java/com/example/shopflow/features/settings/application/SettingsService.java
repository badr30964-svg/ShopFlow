package com.example.shopflow.features.settings.application;

import com.example.shopflow.features.audit.application.AuditService;
import com.example.shopflow.features.settings.domain.AppSetting;
import com.example.shopflow.features.settings.infrastructure.AppSettingRepository;
import com.example.shopflow.features.settings.presentation.dto.SettingResponse;
import com.example.shopflow.features.user.domain.AppUser;
import com.example.shopflow.shared.exception.BusinessException;
import com.example.shopflow.shared.exception.ResourceNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class SettingsService {

    private final AppSettingRepository appSettingRepository;
    private final AuditService auditService;

    public SettingsService(
            AppSettingRepository appSettingRepository,
            AuditService auditService
    ) {
        this.appSettingRepository = appSettingRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<SettingResponse> getSettings() {
        return appSettingRepository.findAll(Sort.by("key")).stream()
                .map(SettingResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public String getValue(String key, String fallback) {
        return appSettingRepository.findById(key)
                .map(AppSetting::getValue)
                .orElse(fallback);
    }

    @Transactional
    public SettingResponse updateSetting(
            String key,
            String value,
            AppUser actingUser
    ) {
        AppSetting setting = appSettingRepository.findById(key)
                .orElseThrow(() -> new ResourceNotFoundException("Setting not found"));
        String normalised = validate(key, value);
        String previous = setting.getValue();
        setting.changeValue(normalised, actingUser);
        appSettingRepository.saveAndFlush(setting);
        auditService.record(
                actingUser.getId(),
                "SETTING_UPDATED",
                "app_settings",
                null,
                "{\"key\":\"" + key + "\",\"previous\":\"" + previous
                        + "\",\"value\":\"" + normalised + "\"}"
        );
        return SettingResponse.from(setting);
    }

    private String validate(String key, String value) {
        String trimmed = value.trim();
        switch (key) {
            case "tax.default-rate", "discount.max-percentage" ->
                    requirePercentage(key, trimmed);
            case "inventory.allow-negative" -> {
                if (!trimmed.equalsIgnoreCase("true") && !trimmed.equalsIgnoreCase("false")) {
                    throw new BusinessException(
                            "Setting " + key + " must be true or false"
                    );
                }
                return trimmed.toLowerCase();
            }
            case "store.name" -> {
                if (trimmed.isEmpty()) {
                    throw new BusinessException("Store name cannot be empty");
                }
                return trimmed;
            }
            default -> throw new BusinessException("Unknown setting: " + key);
        }
        return trimmed;
    }

    private void requirePercentage(String key, String value) {
        try {
            BigDecimal parsed = new BigDecimal(value);
            if (parsed.compareTo(BigDecimal.ZERO) < 0
                    || parsed.compareTo(new BigDecimal("100")) > 0) {
                throw new BusinessException(
                        "Setting " + key + " must be between 0 and 100"
                );
            }
        } catch (NumberFormatException exception) {
            throw new BusinessException("Setting " + key + " must be a number");
        }
    }
}
