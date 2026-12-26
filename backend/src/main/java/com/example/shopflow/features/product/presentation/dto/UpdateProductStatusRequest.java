package com.example.shopflow.features.product.presentation.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateProductStatusRequest(
        @NotNull(message = "Active flag is required")
        Boolean active
) {
}
