package com.example.shopflow.features.supplier.presentation;

import com.example.shopflow.features.supplier.application.SupplierService;
import com.example.shopflow.features.supplier.presentation.dto.SupplierRequest;
import com.example.shopflow.features.supplier.presentation.dto.SupplierResponse;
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

@RestController
@RequestMapping("/api/v1/suppliers")
@Validated
@PreAuthorize("hasRole('MANAGER')")
public class SupplierController {

    private final SupplierService supplierService;

    public SupplierController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<SupplierResponse>>> getSuppliers(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Page index must not be negative")
            int page,
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "Page size must be at least 1")
            @Max(value = 100, message = "Page size must not exceed 100")
            int size,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<PageResponse<SupplierResponse>> response = new ApiResponse<>(
                true,
                "Suppliers retrieved successfully",
                supplierService.getSuppliers(search, active, page, size),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SupplierResponse>> getSupplier(
            @PathVariable Long id,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<SupplierResponse> response = new ApiResponse<>(
                true,
                "Supplier retrieved successfully",
                supplierService.getSupplier(id),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<SupplierResponse>> createSupplier(
            @Valid @RequestBody SupplierRequest request,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<SupplierResponse> response = new ApiResponse<>(
                true,
                "Supplier created successfully",
                supplierService.createSupplier(request),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<SupplierResponse>> updateSupplier(
            @PathVariable Long id,
            @Valid @RequestBody SupplierRequest request,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<SupplierResponse> response = new ApiResponse<>(
                true,
                "Supplier updated successfully",
                supplierService.updateSupplier(id, request),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<SupplierResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam boolean active,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<SupplierResponse> response = new ApiResponse<>(
                true,
                "Supplier status updated successfully",
                supplierService.updateStatus(id, active),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }
}
