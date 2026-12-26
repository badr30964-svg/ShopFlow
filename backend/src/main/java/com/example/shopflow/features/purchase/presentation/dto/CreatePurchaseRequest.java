package com.example.shopflow.features.purchase.presentation.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreatePurchaseRequest(
        @NotNull(message = "Supplier is required")
        Long supplierId,
        @NotNull(message = "Warehouse is required")
        Long warehouseId,
        @Size(max = 2000, message = "Notes must not exceed 2000 characters")
        String notes,
        @NotEmpty(message = "At least one item is required")
        List<@Valid PurchaseItemRequest> items
) {
}
