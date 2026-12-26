package com.example.shopflow.features.inventory.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record WarehouseRequest(
        @NotBlank(message = "Warehouse name is required")
        @Size(max = 200, message = "Warehouse name must not exceed 200 characters")
        String name,
        @Size(max = 2000, message = "Address must not exceed 2000 characters")
        String address
) {
}
