package com.example.shopflow.features.customer.presentation;

import com.example.shopflow.features.customer.application.CustomerService;
import com.example.shopflow.features.customer.presentation.dto.CustomerAccountResponse;
import com.example.shopflow.features.customer.presentation.dto.CustomerRequest;
import com.example.shopflow.features.customer.presentation.dto.CustomerResponse;
import com.example.shopflow.features.payment.application.PaymentService;
import com.example.shopflow.features.payment.presentation.dto.PaymentResponse;
import com.example.shopflow.shared.response.ApiResponse;
import com.example.shopflow.shared.response.PageResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
@Validated
public class CustomerController {

    private final CustomerService customerService;
    private final PaymentService paymentService;

    public CustomerController(
            CustomerService customerService,
            PaymentService paymentService
    ) {
        this.customerService = customerService;
        this.paymentService = paymentService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<CustomerResponse>>> getCustomers(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Page index must not be negative")
            int page,
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "Page size must be at least 1")
            @Max(value = 100, message = "Page size must not exceed 100")
            int size,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<PageResponse<CustomerResponse>> response = new ApiResponse<>(
                true,
                "Customers retrieved successfully",
                customerService.getCustomers(search, page, size),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerResponse>> getCustomer(
            @PathVariable Long id,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<CustomerResponse> response = new ApiResponse<>(
                true,
                "Customer retrieved successfully",
                customerService.getCustomer(id),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CustomerResponse>> createCustomer(
            @Valid @RequestBody CustomerRequest request,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<CustomerResponse> response = new ApiResponse<>(
                true,
                "Customer created successfully",
                customerService.createCustomer(request),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<CustomerResponse>> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody CustomerRequest request,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<CustomerResponse> response = new ApiResponse<>(
                true,
                "Customer updated successfully",
                customerService.updateCustomer(id, request),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<CustomerResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam boolean active,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<CustomerResponse> response = new ApiResponse<>(
                true,
                "Customer status updated successfully",
                customerService.updateStatus(id, active),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/account")
    public ResponseEntity<ApiResponse<CustomerAccountResponse>> getAccount(
            @PathVariable Long id,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<CustomerAccountResponse> response = new ApiResponse<>(
                true,
                "Customer account retrieved successfully",
                customerService.getAccount(id),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/payments")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getPayments(
            @PathVariable Long id,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<List<PaymentResponse>> response = new ApiResponse<>(
                true,
                "Customer payments retrieved successfully",
                paymentService.getCustomerPayments(id),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }
}
