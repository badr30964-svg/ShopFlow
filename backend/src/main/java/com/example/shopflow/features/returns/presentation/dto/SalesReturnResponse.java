package com.example.shopflow.features.returns.presentation.dto;

import com.example.shopflow.features.returns.domain.ReturnStatus;
import com.example.shopflow.features.returns.domain.SalesReturn;
import com.example.shopflow.features.returns.domain.SalesReturnItem;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record SalesReturnResponse(
        Long id,
        String returnNumber,
        Long saleId,
        String invoiceNumber,
        ReturnStatus status,
        String reason,
        String inspectionResult,
        boolean restock,
        BigDecimal refundAmount,
        String requestedBy,
        String approvedBy,
        Instant createdAt,
        Instant completedAt,
        List<Line> items
) {

    public record Line(
            Long id,
            Long saleItemId,
            Long productId,
            String sku,
            String productName,
            BigDecimal quantity,
            BigDecimal unitPrice,
            BigDecimal subtotal
    ) {

        public static Line from(SalesReturnItem item) {
            return new Line(
                    item.getId(),
                    item.getSaleItem().getId(),
                    item.getProduct().getId(),
                    item.getProduct().getSku(),
                    item.getProduct().getName(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    item.getSubtotal()
            );
        }
    }

    public static SalesReturnResponse from(SalesReturn salesReturn) {
        return new SalesReturnResponse(
                salesReturn.getId(),
                salesReturn.getReturnNumber(),
                salesReturn.getSale().getId(),
                salesReturn.getSale().getInvoiceNumber(),
                salesReturn.getStatus(),
                salesReturn.getReason(),
                salesReturn.getInspectionResult(),
                Boolean.TRUE.equals(salesReturn.getRestock()),
                salesReturn.getRefundAmount(),
                salesReturn.getRequestedBy().getFullName(),
                salesReturn.getApprovedBy() == null
                        ? null
                        : salesReturn.getApprovedBy().getFullName(),
                salesReturn.getCreatedAt(),
                salesReturn.getCompletedAt(),
                salesReturn.getItems().stream().map(Line::from).toList()
        );
    }
}
