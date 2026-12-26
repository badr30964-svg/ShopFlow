package com.example.shopflow.features.payment.presentation.dto;

import com.example.shopflow.features.payment.domain.Payment;
import com.example.shopflow.features.payment.domain.PaymentMethod;
import com.example.shopflow.features.payment.domain.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(
        Long id,
        Long saleId,
        String invoiceNumber,
        BigDecimal amount,
        PaymentMethod paymentMethod,
        PaymentStatus status,
        String transactionReference,
        Instant paidAt
) {

    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getSale().getId(),
                payment.getSale().getInvoiceNumber(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getStatus(),
                payment.getTransactionReference(),
                payment.getPaidAt()
        );
    }
}
