package com.example.shopflow.features.inventory.presentation.dto;

import java.math.BigDecimal;

public record LowStockResponse(
        Long productId,
        String sku,
        String productName,
        BigDecimal minStockLevel,
        BigDecimal quantity
) {
}
