package com.example.shopflow.features.product.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "Category name is required")
        @Size(max = 100, message = "Category name must not exceed 100 characters")
        String name,
        @Size(max = 2000, message = "Description must not exceed 2000 characters")
        String description
) {
}
