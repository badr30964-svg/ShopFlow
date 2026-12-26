package com.example.shopflow.features.reporting.presentation.dto;

import java.math.BigDecimal;

public record GrossProfitResponse(
        BigDecimal revenue,
        BigDecimal costOfGoods,
        BigDecimal grossProfit
) {
}
