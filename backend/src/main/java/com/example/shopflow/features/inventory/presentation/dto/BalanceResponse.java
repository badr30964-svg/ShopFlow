package com.example.shopflow.features.inventory.presentation.dto;

import com.example.shopflow.features.inventory.domain.InventoryBalance;

import java.math.BigDecimal;
import java.time.Instant;

public record BalanceResponse(
        Long productId,
        String sku,
        String productName,
        Long warehouseId,
        String warehouseName,
        BigDecimal quantity,
        BigDecimal minStockLevel,
        boolean lowStock,
        Instant updatedAt
) {

    public static BalanceResponse from(InventoryBalance balance) {
        BigDecimal quantity = balance.getQuantity();
        BigDecimal minStockLevel = balance.getProduct().getMinStockLevel();
        return new BalanceResponse(
                balance.getProduct().getId(),
                balance.getProduct().getSku(),
                balance.getProduct().getName(),
                balance.getWarehouse().getId(),
                balance.getWarehouse().getName(),
                quantity,
                minStockLevel,
                quantity.compareTo(minStockLevel) <= 0,
                balance.getUpdatedAt()
        );
    }
}
