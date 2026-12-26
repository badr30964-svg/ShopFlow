package com.example.shopflow.features.reporting.presentation.dto;

import java.math.BigDecimal;

public record InventoryReportResponse(
        BigDecimal stockValue,
        BigDecimal totalQuantity,
        long lowStockProducts
) {
}
