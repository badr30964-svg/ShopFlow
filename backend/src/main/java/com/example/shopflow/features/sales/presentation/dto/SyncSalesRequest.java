package com.example.shopflow.features.sales.presentation.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record SyncSalesRequest(
        @NotEmpty(message = "At least one offline sale is required")
        List<@Valid SyncSaleRequest> sales
) {
}
