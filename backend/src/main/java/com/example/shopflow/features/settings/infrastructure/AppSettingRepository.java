package com.example.shopflow.features.settings.infrastructure;

import com.example.shopflow.features.settings.domain.AppSetting;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppSettingRepository extends JpaRepository<AppSetting, String> {
}
