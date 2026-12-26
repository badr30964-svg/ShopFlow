package com.example.shopflow.features.purchase.presentation.dto;

import com.example.shopflow.features.purchase.domain.Purchase;
import com.example.shopflow.features.purchase.domain.PurchaseStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record PurchaseSummaryResponse(
        Long id,
        String invoiceNumber,
        String supplierInvoiceNumber,
        PurchaseStatus status,
        String supplierName,
        String warehouseName,
        BigDecimal totalAmount,
        Instant createdAt,
        Instant receivedAt
) {

    public static PurchaseSummaryResponse from(Purchase purchase) {
        return new PurchaseSummaryResponse(
                purchase.getId(),
                purchase.getInvoiceNumber(),
                purchase.getSupplierInvoiceNumber(),
                purchase.getStatus(),
                purchase.getSupplier().getName(),
                purchase.getWarehouse().getName(),
                purchase.getTotalAmount(),
                purchase.getCreatedAt(),
                purchase.getReceivedAt()
        );
    }
}
