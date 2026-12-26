package com.example.shopflow.features.reporting.presentation.dto;

import java.math.BigDecimal;

public record PurchasesSummaryResponse(
        long receivedPurchases,
        BigDecimal totalSpend
) {
}
