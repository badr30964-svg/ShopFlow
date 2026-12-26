package com.example.shopflow.features.payment.presentation;

import com.example.shopflow.features.payment.application.PaymentService;
import com.example.shopflow.features.payment.presentation.dto.PaymentRequest;
import com.example.shopflow.features.payment.presentation.dto.PaymentResponse;
import com.example.shopflow.shared.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/sales/{saleId}/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getPayments(
            @PathVariable Long saleId,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<List<PaymentResponse>> response = new ApiResponse<>(
                true,
                "Payments retrieved successfully",
                paymentService.getSalePayments(saleId),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponse>> recordPayment(
            @PathVariable Long saleId,
            @Valid @RequestBody PaymentRequest request,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<PaymentResponse> response = new ApiResponse<>(
                true,
                "Payment recorded successfully",
                paymentService.recordPayment(saleId, request),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
