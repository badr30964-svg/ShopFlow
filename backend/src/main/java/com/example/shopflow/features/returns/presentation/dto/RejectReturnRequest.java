package com.example.shopflow.features.returns.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectReturnRequest(
        @NotBlank(message = "Rejection notes are required")
        @Size(max = 1000, message = "Notes must not exceed 1000 characters")
        String notes
) {
}
