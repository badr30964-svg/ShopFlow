package com.example.shopflow.features.sales.presentation.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record SaleDiscountRequest(
        @NotNull(message = "Discount amount is required")
        @DecimalMin(value = "0.00", message = "Discount must not be negative")
        @Digits(integer = 12, fraction = 2, message = "Discount must have at most 2 decimals")
        BigDecimal discountAmount
) {
}
