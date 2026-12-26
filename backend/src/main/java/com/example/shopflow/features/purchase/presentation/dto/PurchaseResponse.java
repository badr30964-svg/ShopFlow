package com.example.shopflow.features.purchase.presentation.dto;

import com.example.shopflow.features.purchase.domain.Purchase;
import com.example.shopflow.features.purchase.domain.PurchaseStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record PurchaseResponse(
        Long id,
        String invoiceNumber,
        String supplierInvoiceNumber,
        PurchaseStatus status,
        Long supplierId,
        String supplierName,
        Long warehouseId,
        String warehouseName,
        Long createdById,
        String createdByName,
        BigDecimal subtotal,
        BigDecimal discountAmount,
        BigDecimal totalAmount,
        String notes,
        Instant createdAt,
        Instant receivedAt,
        List<PurchaseItemResponse> items
) {

    public static PurchaseResponse from(Purchase purchase) {
        return new PurchaseResponse(
                purchase.getId(),
                purchase.getInvoiceNumber(),
                purchase.getSupplierInvoiceNumber(),
                purchase.getStatus(),
                purchase.getSupplier().getId(),
                purchase.getSupplier().getName(),
                purchase.getWarehouse().getId(),
                purchase.getWarehouse().getName(),
                purchase.getCreatedBy().getId(),
                purchase.getCreatedBy().getFullName(),
                purchase.getSubtotal(),
                purchase.getDiscountAmount(),
                purchase.getTotalAmount(),
                purchase.getNotes(),
                purchase.getCreatedAt(),
                purchase.getReceivedAt(),
                purchase.getItems().stream().map(PurchaseItemResponse::from).toList()
        );
    }
}
