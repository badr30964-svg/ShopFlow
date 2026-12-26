package com.example.shopflow.features.product.presentation.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank(message = "SKU is required")
        @Size(max = 50, message = "SKU must not exceed 50 characters")
        String sku,
        @NotBlank(message = "Product name is required")
        @Size(max = 200, message = "Product name must not exceed 200 characters")
        String name,
        @Size(max = 2000, message = "Description must not exceed 2000 characters")
        String description,
        Long categoryId,
        @NotNull(message = "Selling price is required")
        @DecimalMin(value = "0.00", message = "Selling price must not be negative")
        @Digits(integer = 10, fraction = 2, message = "Selling price must have at most 2 decimals")
        BigDecimal sellingPrice,
        @NotNull(message = "Cost price is required")
        @DecimalMin(value = "0.00", message = "Cost price must not be negative")
        @Digits(integer = 10, fraction = 2, message = "Cost price must have at most 2 decimals")
        BigDecimal costPrice,
        @NotNull(message = "Minimum stock level is required")
        @DecimalMin(value = "0.00", message = "Minimum stock level must not be negative")
        @Digits(integer = 10, fraction = 2, message = "Minimum stock level must have at most 2 decimals")
        BigDecimal minStockLevel
) {
}
