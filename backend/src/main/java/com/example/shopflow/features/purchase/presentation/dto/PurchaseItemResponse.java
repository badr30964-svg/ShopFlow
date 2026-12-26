package com.example.shopflow.features.purchase.presentation.dto;

import com.example.shopflow.features.purchase.domain.PurchaseItem;

import java.math.BigDecimal;

public record PurchaseItemResponse(
        Long id,
        Long productId,
        String sku,
        String productName,
        BigDecimal orderedQuantity,
        BigDecimal receivedQuantity,
        BigDecimal remainingQuantity,
        BigDecimal unitCost,
        BigDecimal subtotal
) {

    public static PurchaseItemResponse from(PurchaseItem item) {
        return new PurchaseItemResponse(
                item.getId(),
                item.getProduct().getId(),
                item.getProduct().getSku(),
                item.getProduct().getName(),
                item.getOrderedQuantity(),
                item.getReceivedQuantity(),
                item.getRemainingQuantity(),
                item.getUnitCost(),
                item.getSubtotal()
        );
    }
}
