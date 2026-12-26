package com.example.shopflow.features.sales.presentation.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record SyncSaleRequest(
        @NotNull(message = "Client transaction id is required")
        UUID clientTransactionId,
        @NotNull(message = "Warehouse is required")
        Long warehouseId,
        Long customerId,
        List<@Valid SaleItemRequest> items
) {
}
