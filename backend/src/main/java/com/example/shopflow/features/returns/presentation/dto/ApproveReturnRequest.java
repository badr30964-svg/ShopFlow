package com.example.shopflow.features.returns.presentation.dto;

import jakarta.validation.constraints.Size;

public record ApproveReturnRequest(
        @Size(max = 1000, message = "Inspection result must not exceed 1000 characters")
        String inspectionResult,
        Boolean restock
) {
}
