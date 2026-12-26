package com.example.shopflow.features.returns.presentation.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record SalesReturnItemRequest(
        @NotNull(message = "Sale item is required")
        Long saleItemId,
        @NotNull(message = "Quantity is required")
        @DecimalMin(value = "0.001", message = "Quantity must be greater than zero")
        @Digits(integer = 10, fraction = 3, message = "Quantity must have at most 3 decimals")
        BigDecimal quantity
) {
}
