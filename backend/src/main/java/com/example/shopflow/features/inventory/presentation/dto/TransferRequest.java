package com.example.shopflow.features.inventory.presentation.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record TransferRequest(
        @NotNull(message = "Product is required")
        Long productId,
        @NotNull(message = "Source warehouse is required")
        Long fromWarehouseId,
        @NotNull(message = "Destination warehouse is required")
        Long toWarehouseId,
        @NotNull(message = "Quantity is required")
        @DecimalMin(value = "0.001", message = "Quantity must be greater than zero")
        @Digits(integer = 10, fraction = 3, message = "Quantity must have at most 3 decimals")
        BigDecimal quantity,
        @Size(max = 1000, message = "Reason must not exceed 1000 characters")
        String reason
) {
}
