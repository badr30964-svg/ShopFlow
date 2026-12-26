package com.example.shopflow.features.returns.presentation.dto;

import com.example.shopflow.features.returns.domain.PurchaseReturn;
import com.example.shopflow.features.returns.domain.PurchaseReturnItem;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record PurchaseReturnResponse(
        Long id,
        String returnNumber,
        Long purchaseId,
        Long supplierId,
        String status,
        String reason,
        BigDecimal totalAmount,
        Instant createdAt,
        List<Line> items
) {

    public record Line(
            Long productId,
            String sku,
            String productName,
            BigDecimal quantity,
            BigDecimal unitCost,
            BigDecimal subtotal
    ) {

        public static Line from(PurchaseReturnItem item) {
            return new Line(
                    item.getProduct().getId(),
                    item.getProduct().getSku(),
                    item.getProduct().getName(),
                    item.getQuantity(),
                    item.getUnitCost(),
                    item.getSubtotal()
            );
        }
    }

    public static PurchaseReturnResponse from(PurchaseReturn purchaseReturn) {
        return new PurchaseReturnResponse(
                purchaseReturn.getId(),
                purchaseReturn.getReturnNumber(),
                purchaseReturn.getPurchase().getId(),
                purchaseReturn.getSupplier().getId(),
                purchaseReturn.getStatus().name(),
                purchaseReturn.getReason(),
                purchaseReturn.getTotalAmount(),
                purchaseReturn.getCreatedAt(),
                purchaseReturn.getItems().stream().map(Line::from).toList()
        );
    }
}
