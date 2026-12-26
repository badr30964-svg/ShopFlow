package com.example.shopflow.features.settings.presentation.dto;

import com.example.shopflow.features.settings.domain.AppSetting;

import java.time.Instant;

public record SettingResponse(
        String key,
        String value,
        String description,
        String updatedBy,
        Instant updatedAt
) {

    public static SettingResponse from(AppSetting setting) {
        return new SettingResponse(
                setting.getKey(),
                setting.getValue(),
                setting.getDescription(),
                setting.getUpdatedBy() == null
                        ? null
                        : setting.getUpdatedBy().getFullName(),
                setting.getUpdatedAt()
        );
    }
}
