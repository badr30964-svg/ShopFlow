package com.example.shopflow.features.reporting.presentation.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SalesByDayResponse(
        LocalDate date,
        long salesCount,
        BigDecimal total
) {
}
