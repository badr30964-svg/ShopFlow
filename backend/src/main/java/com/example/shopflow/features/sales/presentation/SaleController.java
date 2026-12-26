package com.example.shopflow.features.sales.presentation;

import com.example.shopflow.features.sales.application.SaleService;
import com.example.shopflow.features.sales.application.SaleSyncService;
import com.example.shopflow.features.sales.presentation.dto.SyncSaleResult;
import com.example.shopflow.features.sales.presentation.dto.SyncSalesRequest;
import com.example.shopflow.features.sales.domain.SaleStatus;
import com.example.shopflow.features.sales.presentation.dto.CreateSaleRequest;
import com.example.shopflow.features.sales.presentation.dto.ReceiptResponse;
import com.example.shopflow.features.sales.presentation.dto.SaleDiscountRequest;
import com.example.shopflow.features.sales.presentation.dto.SaleItemRequest;
import com.example.shopflow.features.sales.presentation.dto.SaleResponse;
import com.example.shopflow.features.sales.presentation.dto.SaleSummaryResponse;
import com.example.shopflow.features.sales.presentation.dto.UpdateSaleItemRequest;
import com.example.shopflow.shared.response.ApiResponse;
import com.example.shopflow.shared.response.PageResponse;
import com.example.shopflow.shared.security.CurrentUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/v1/sales")
@Validated
public class SaleController {

    private final SaleService saleService;
    private final SaleSyncService saleSyncService;
    private final CurrentUserService currentUserService;

    public SaleController(
            SaleService saleService,
            SaleSyncService saleSyncService,
            CurrentUserService currentUserService
    ) {
        this.saleService = saleService;
        this.saleSyncService = saleSyncService;
        this.currentUserService = currentUserService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<SaleResponse>> createSale(
            @Valid @RequestBody CreateSaleRequest request,
            @AuthenticationPrincipal Jwt jwt,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<SaleResponse> response = new ApiResponse<>(
                true,
                "Sale created successfully",
                saleService.createSale(request, currentUserService.require(jwt)),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<SaleSummaryResponse>>> getSales(
            @RequestParam(required = false) SaleStatus status,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant to,
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Page index must not be negative")
            int page,
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "Page size must be at least 1")
            @Max(value = 100, message = "Page size must not exceed 100")
            int size,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<PageResponse<SaleSummaryResponse>> response = new ApiResponse<>(
                true,
                "Sales retrieved successfully",
                saleService.getSales(
                        status,
                        warehouseId,
                        customerId,
                        from,
                        to,
                        page,
                        size
                ),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SaleResponse>> getSale(
            @PathVariable Long id,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<SaleResponse> response = new ApiResponse<>(
                true,
                "Sale retrieved successfully",
                saleService.getSale(id),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/items")
    public ResponseEntity<ApiResponse<SaleResponse>> addItem(
            @PathVariable Long id,
            @Valid @RequestBody SaleItemRequest request,
            @AuthenticationPrincipal Jwt jwt,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<SaleResponse> response = new ApiResponse<>(
                true,
                "Sale item added successfully",
                saleService.addItem(id, request, currentUserService.require(jwt)),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/items/{itemId}")
    public ResponseEntity<ApiResponse<SaleResponse>> updateItemQuantity(
            @PathVariable Long id,
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateSaleItemRequest request,
            @AuthenticationPrincipal Jwt jwt,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<SaleResponse> response = new ApiResponse<>(
                true,
                "Sale item updated successfully",
                saleService.updateItemQuantity(
                        id,
                        itemId,
                        request,
                        currentUserService.require(jwt)
                ),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}/items/{itemId}")
    public ResponseEntity<ApiResponse<SaleResponse>> removeItem(
            @PathVariable Long id,
            @PathVariable Long itemId,
            @AuthenticationPrincipal Jwt jwt,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<SaleResponse> response = new ApiResponse<>(
                true,
                "Sale item removed successfully",
                saleService.removeItem(id, itemId, currentUserService.require(jwt)),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/discount")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<SaleResponse>> applyDiscount(
            @PathVariable Long id,
            @Valid @RequestBody SaleDiscountRequest request,
            @AuthenticationPrincipal Jwt jwt,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<SaleResponse> response = new ApiResponse<>(
                true,
                "Sale discount applied successfully",
                saleService.applyDiscount(id, request, currentUserService.require(jwt)),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/customer")
    public ResponseEntity<ApiResponse<SaleResponse>> attachCustomer(
            @PathVariable Long id,
            @RequestParam(required = false) Long customerId,
            @AuthenticationPrincipal Jwt jwt,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<SaleResponse> response = new ApiResponse<>(
                true,
                "Sale customer updated successfully",
                saleService.attachCustomer(
                        id,
                        customerId,
                        currentUserService.require(jwt)
                ),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<ApiResponse<SaleResponse>> confirmSale(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<SaleResponse> response = new ApiResponse<>(
                true,
                "Sale confirmed successfully",
                saleService.confirmSale(id, currentUserService.require(jwt)),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<SaleResponse>> cancelSale(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<SaleResponse> response = new ApiResponse<>(
                true,
                "Sale cancelled successfully",
                saleService.cancelSale(id, currentUserService.require(jwt)),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/receipt")
    public ResponseEntity<ApiResponse<ReceiptResponse>> getReceipt(
            @PathVariable Long id,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<ReceiptResponse> response = new ApiResponse<>(
                true,
                "Receipt retrieved successfully",
                saleService.getReceipt(id),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/sync")
    public ResponseEntity<ApiResponse<List<SyncSaleResult>>> syncOfflineSales(
            @Valid @RequestBody SyncSalesRequest request,
            @AuthenticationPrincipal Jwt jwt,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<List<SyncSaleResult>> response = new ApiResponse<>(
                true,
                "Offline sales processed",
                saleSyncService.sync(request, currentUserService.require(jwt)),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }
}
