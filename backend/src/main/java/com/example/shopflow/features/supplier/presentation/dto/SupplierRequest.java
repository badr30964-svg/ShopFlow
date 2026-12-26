package com.example.shopflow.features.supplier.presentation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SupplierRequest(
        @NotBlank(message = "Supplier name is required")
        @Size(max = 200, message = "Supplier name must not exceed 200 characters")
        String name,
        @Size(max = 30, message = "Phone must not exceed 30 characters")
        String phone,
        @Email(message = "Email must be valid")
        @Size(max = 255, message = "Email must not exceed 255 characters")
        String email,
        @Size(max = 2000, message = "Address must not exceed 2000 characters")
        String address,
        @Size(max = 2000, message = "Notes must not exceed 2000 characters")
        String notes
) {
}
