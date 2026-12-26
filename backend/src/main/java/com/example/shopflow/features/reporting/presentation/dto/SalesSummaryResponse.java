package com.example.shopflow.features.reporting.presentation.dto;

import java.math.BigDecimal;

public record SalesSummaryResponse(
        long completedSales,
        BigDecimal subtotal,
        BigDecimal discounts,
        BigDecimal tax,
        BigDecimal netSales
) {
}
