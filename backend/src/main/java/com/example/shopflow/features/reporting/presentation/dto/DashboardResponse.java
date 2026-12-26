package com.example.shopflow.features.reporting.presentation.dto;

import java.math.BigDecimal;

public record DashboardResponse(
        SalesSummaryResponse todaySales,
        InventoryReportResponse inventory,
        BigDecimal customerOutstanding,
        long lowStockProducts
) {
}
