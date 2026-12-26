package com.example.shopflow.features.sales.presentation.dto;

import com.example.shopflow.features.sales.domain.SaleSource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record CreateSaleRequest(
        @NotNull(message = "Warehouse is required")
        Long warehouseId,
        Long customerId,
        SaleSource source,
        UUID clientTransactionId,
        List<@Valid SaleItemRequest> items
) {
}
