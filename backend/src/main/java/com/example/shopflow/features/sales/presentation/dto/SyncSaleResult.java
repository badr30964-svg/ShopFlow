package com.example.shopflow.features.sales.presentation.dto;

import java.util.UUID;

public record SyncSaleResult(
        UUID clientTransactionId,
        String status,
        Long saleId,
        String invoiceNumber,
        String message
) {
}
