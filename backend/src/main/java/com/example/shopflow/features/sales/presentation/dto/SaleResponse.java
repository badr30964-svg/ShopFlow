package com.example.shopflow.features.sales.presentation.dto;

import com.example.shopflow.features.sales.domain.Sale;
import com.example.shopflow.features.sales.domain.SaleSource;
import com.example.shopflow.features.sales.domain.SaleStatus;
import com.example.shopflow.features.sales.domain.SyncStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record SaleResponse(
        Long id,
        String invoiceNumber,
        SaleStatus status,
        SaleSource source,
        SyncStatus syncStatus,
        Long warehouseId,
        String warehouseName,
        Long customerId,
        String customerName,
        Long cashierId,
        String cashierName,
        BigDecimal subtotal,
        BigDecimal discountAmount,
        BigDecimal taxRate,
        BigDecimal taxAmount,
        BigDecimal totalAmount,
        BigDecimal grossProfit,
        Instant createdAt,
        Instant completedAt,
        List<SaleItemResponse> items
) {

    public static SaleResponse from(Sale sale) {
        return new SaleResponse(
                sale.getId(),
                sale.getInvoiceNumber(),
                sale.getStatus(),
                sale.getSource(),
                sale.getSyncStatus(),
                sale.getWarehouse().getId(),
                sale.getWarehouse().getName(),
                sale.getCustomer() == null ? null : sale.getCustomer().getId(),
                sale.getCustomer() == null ? null : sale.getCustomer().getFullName(),
                sale.getUser().getId(),
                sale.getUser().getFullName(),
                sale.getSubtotal(),
                sale.getDiscountAmount(),
                sale.getTaxRate(),
                sale.getTaxAmount(),
                sale.getTotalAmount(),
                sale.getGrossProfit(),
                sale.getCreatedAt(),
                sale.getCompletedAt(),
                sale.getItems().stream().map(SaleItemResponse::from).toList()
        );
    }
}
