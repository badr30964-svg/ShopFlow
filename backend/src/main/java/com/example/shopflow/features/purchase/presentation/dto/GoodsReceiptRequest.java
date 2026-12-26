package com.example.shopflow.features.purchase.presentation.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record GoodsReceiptRequest(
        @Size(max = 100, message = "Supplier invoice number must not exceed 100 characters")
        String supplierInvoiceNumber,
        @NotEmpty(message = "At least one received line is required")
        List<@Valid GoodsReceiptLine> items
) {

    public record GoodsReceiptLine(
            @jakarta.validation.constraints.NotNull(message = "Purchase item is required")
            Long purchaseItemId,
            @jakarta.validation.constraints.NotNull(message = "Quantity is required")
            @jakarta.validation.constraints.DecimalMin(
                    value = "0.001",
                    message = "Quantity must be greater than zero"
            )
            @jakarta.validation.constraints.Digits(
                    integer = 10,
                    fraction = 3,
                    message = "Quantity must have at most 3 decimals"
            )
            java.math.BigDecimal quantity
    ) {
    }
}
