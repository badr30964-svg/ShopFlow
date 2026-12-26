package com.example.shopflow.features.sales.presentation.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record ReceiptResponse(
        String storeName,
        String invoiceNumber,
        String status,
        Instant issuedAt,
        String cashierName,
        String customerName,
        String warehouseName,
        List<ReceiptLine> lines,
        BigDecimal subtotal,
        BigDecimal discountAmount,
        BigDecimal taxAmount,
        BigDecimal totalAmount
) {

    public record ReceiptLine(
            String productName,
            String sku,
            BigDecimal quantity,
            BigDecimal unitPrice,
            BigDecimal subtotal
    ) {
    }
}
