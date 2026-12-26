package com.example.shopflow.features.purchase.presentation;

import com.example.shopflow.features.inventory.presentation.dto.MovementResponse;
import com.example.shopflow.features.purchase.application.PurchaseService;
import com.example.shopflow.features.purchase.domain.PurchaseStatus;
import com.example.shopflow.features.purchase.presentation.dto.CreatePurchaseRequest;
import com.example.shopflow.features.purchase.presentation.dto.GoodsReceiptRequest;
import com.example.shopflow.features.purchase.presentation.dto.PurchaseResponse;
import com.example.shopflow.features.purchase.presentation.dto.PurchaseSummaryResponse;
import com.example.shopflow.features.returns.application.ReturnService;
import com.example.shopflow.features.returns.presentation.dto.CreatePurchaseReturnRequest;
import com.example.shopflow.features.returns.presentation.dto.PurchaseReturnResponse;
import com.example.shopflow.shared.response.ApiResponse;
import com.example.shopflow.shared.response.PageResponse;
import com.example.shopflow.shared.security.CurrentUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/purchases")
@Validated
@PreAuthorize("hasRole('MANAGER')")
public class PurchaseController {

    private final PurchaseService purchaseService;
    private final ReturnService returnService;
    private final CurrentUserService currentUserService;

    public PurchaseController(
            PurchaseService purchaseService,
            ReturnService returnService,
            CurrentUserService currentUserService
    ) {
        this.purchaseService = purchaseService;
        this.returnService = returnService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<PurchaseSummaryResponse>>> getPurchases(
            @RequestParam(required = false) PurchaseStatus status,
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Page index must not be negative")
            int page,
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "Page size must be at least 1")
            @Max(value = 100, message = "Page size must not exceed 100")
            int size,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<PageResponse<PurchaseSummaryResponse>> response = new ApiResponse<>(
                true,
                "Purchase orders retrieved successfully",
                purchaseService.getPurchases(status, supplierId, warehouseId, page, size),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PurchaseResponse>> getPurchase(
            @PathVariable Long id,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<PurchaseResponse> response = new ApiResponse<>(
                true,
                "Purchase order retrieved successfully",
                purchaseService.getPurchase(id),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PurchaseResponse>> createPurchase(
            @Valid @RequestBody CreatePurchaseRequest request,
            @AuthenticationPrincipal Jwt jwt,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<PurchaseResponse> response = new ApiResponse<>(
                true,
                "Purchase order created successfully",
                purchaseService.createPurchase(
                        request,
                        currentUserService.require(jwt)
                ),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{id}/order")
    public ResponseEntity<ApiResponse<PurchaseResponse>> orderPurchase(
            @PathVariable Long id,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<PurchaseResponse> response = new ApiResponse<>(
                true,
                "Purchase order marked as ordered",
                purchaseService.orderPurchase(id),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<PurchaseResponse>> cancelPurchase(
            @PathVariable Long id,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<PurchaseResponse> response = new ApiResponse<>(
                true,
                "Purchase order cancelled",
                purchaseService.cancelPurchase(id),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/receipts")
    public ResponseEntity<ApiResponse<PurchaseResponse>> receiveGoods(
            @PathVariable Long id,
            @Valid @RequestBody GoodsReceiptRequest request,
            @AuthenticationPrincipal Jwt jwt,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<PurchaseResponse> response = new ApiResponse<>(
                true,
                "Goods received successfully",
                purchaseService.receiveGoods(
                        id,
                        request,
                        currentUserService.require(jwt)
                ),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/receipts")
    public ResponseEntity<ApiResponse<List<MovementResponse>>> getReceipts(
            @PathVariable Long id,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<List<MovementResponse>> response = new ApiResponse<>(
                true,
                "Purchase receipts retrieved successfully",
                purchaseService.getReceipts(id),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/returns")
    public ResponseEntity<ApiResponse<PurchaseReturnResponse>> createPurchaseReturn(
            @PathVariable Long id,
            @Valid @RequestBody CreatePurchaseReturnRequest request,
            @AuthenticationPrincipal Jwt jwt,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<PurchaseReturnResponse> response = new ApiResponse<>(
                true,
                "Purchase return recorded successfully",
                PurchaseReturnResponse.from(returnService.createPurchaseReturn(
                        id,
                        request,
                        currentUserService.require(jwt)
                )),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
