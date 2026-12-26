package com.example.shopflow.features.payment.application;

import com.example.shopflow.features.customer.infrastructure.CustomerRepository;
import com.example.shopflow.features.payment.domain.Payment;
import com.example.shopflow.features.payment.infrastructure.PaymentRepository;
import com.example.shopflow.features.payment.presentation.dto.PaymentRequest;
import com.example.shopflow.features.payment.presentation.dto.PaymentResponse;
import com.example.shopflow.features.sales.domain.Sale;
import com.example.shopflow.features.sales.domain.SaleStatus;
import com.example.shopflow.features.sales.infrastructure.SaleRepository;
import com.example.shopflow.shared.exception.BusinessException;
import com.example.shopflow.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final SaleRepository saleRepository;
    private final CustomerRepository customerRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            SaleRepository saleRepository,
            CustomerRepository customerRepository
    ) {
        this.paymentRepository = paymentRepository;
        this.saleRepository = saleRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public PaymentResponse recordPayment(Long saleId, PaymentRequest request) {
        Sale sale = saleRepository.findById(saleId)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found"));
        if (sale.getStatus() != SaleStatus.COMPLETED) {
            throw new BusinessException(
                    "Payments can only be recorded against completed sales"
            );
        }
        BigDecimal paid = paymentRepository.sumCompletedBySaleId(saleId);
        BigDecimal remaining = sale.getTotalAmount().subtract(paid);
        if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("This sale is already fully paid");
        }
        if (request.amount().compareTo(remaining) > 0) {
            throw new BusinessException(
                    "Payment exceeds the outstanding balance of " + remaining
            );
        }
        Payment payment = new Payment(
                sale,
                request.amount().setScale(2),
                request.paymentMethod(),
                request.transactionReference()
        );
        return PaymentResponse.from(paymentRepository.saveAndFlush(payment));
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getSalePayments(Long saleId) {
        saleRepository.findById(saleId)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found"));
        return paymentRepository.findBySaleIdOrderByPaidAtDesc(saleId).stream()
                .map(PaymentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getCustomerPayments(Long customerId) {
        customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        return paymentRepository.findByCustomerId(customerId).stream()
                .map(PaymentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public BigDecimal getOutstandingBalance(Long saleId) {
        Sale sale = saleRepository.findById(saleId)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found"));
        return sale.getTotalAmount()
                .subtract(paymentRepository.sumCompletedBySaleId(saleId));
    }
}
