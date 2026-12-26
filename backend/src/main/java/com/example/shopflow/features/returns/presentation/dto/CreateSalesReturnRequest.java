package com.example.shopflow.features.returns.presentation.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateSalesReturnRequest(
        @Size(max = 1000, message = "Reason must not exceed 1000 characters")
        String reason,
        Boolean restock,
        @NotEmpty(message = "At least one returned item is required")
        List<@Valid SalesReturnItemRequest> items
) {
}
