package com.example.shopflow.features.returns.presentation.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record CreatePurchaseReturnRequest(
        @Size(max = 1000, message = "Reason must not exceed 1000 characters")
        String reason,
        @NotEmpty(message = "At least one returned item is required")
        List<@Valid Line> items
) {

    public record Line(
            @NotNull(message = "Product is required")
            Long productId,
            @NotNull(message = "Quantity is required")
            @DecimalMin(value = "0.001", message = "Quantity must be greater than zero")
            @Digits(integer = 10, fraction = 3, message = "Quantity must have at most 3 decimals")
            BigDecimal quantity
    ) {
    }
}
