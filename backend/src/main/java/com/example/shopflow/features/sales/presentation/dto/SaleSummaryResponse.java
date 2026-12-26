package com.example.shopflow.features.sales.presentation.dto;

import com.example.shopflow.features.sales.domain.Sale;
import com.example.shopflow.features.sales.domain.SaleStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record SaleSummaryResponse(
        Long id,
        String invoiceNumber,
        SaleStatus status,
        BigDecimal totalAmount,
        String warehouseName,
        String customerName,
        String cashierName,
        Instant createdAt,
        Instant completedAt
) {

    public static SaleSummaryResponse from(Sale sale) {
        return new SaleSummaryResponse(
                sale.getId(),
                sale.getInvoiceNumber(),
                sale.getStatus(),
                sale.getTotalAmount(),
                sale.getWarehouse().getName(),
                sale.getCustomer() == null ? null : sale.getCustomer().getFullName(),
                sale.getUser().getFullName(),
                sale.getCreatedAt(),
                sale.getCompletedAt()
        );
    }
}
