package com.example.shopflow.features.reporting.presentation.dto;

import java.math.BigDecimal;

public record ReturnsSummaryResponse(
        long completedReturns,
        BigDecimal refundedAmount
) {
}
