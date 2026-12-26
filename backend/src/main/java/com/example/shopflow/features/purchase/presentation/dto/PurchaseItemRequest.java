package com.example.shopflow.features.purchase.presentation.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PurchaseItemRequest(
        @NotNull(message = "Product is required")
        Long productId,
        @NotNull(message = "Quantity is required")
        @DecimalMin(value = "0.001", message = "Quantity must be greater than zero")
        @Digits(integer = 10, fraction = 3, message = "Quantity must have at most 3 decimals")
        BigDecimal quantity,
        @NotNull(message = "Unit cost is required")
        @DecimalMin(value = "0.00", message = "Unit cost must not be negative")
        @Digits(integer = 10, fraction = 2, message = "Unit cost must have at most 2 decimals")
        BigDecimal unitCost
) {
}
