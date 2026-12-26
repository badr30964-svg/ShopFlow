package com.example.shopflow.features.customer.presentation.dto;

import java.math.BigDecimal;

public record CustomerAccountResponse(
        Long customerId,
        String fullName,
        long completedSales,
        BigDecimal totalSales,
        BigDecimal totalPaid,
        BigDecimal outstandingBalance
) {
}
