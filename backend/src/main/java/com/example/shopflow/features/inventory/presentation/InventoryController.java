package com.example.shopflow.features.inventory.presentation;

import com.example.shopflow.features.inventory.application.InventoryService;
import com.example.shopflow.features.inventory.domain.MovementType;
import com.example.shopflow.features.inventory.presentation.dto.BalanceResponse;
import com.example.shopflow.features.inventory.presentation.dto.LowStockResponse;
import com.example.shopflow.features.inventory.presentation.dto.MovementResponse;
import com.example.shopflow.features.inventory.presentation.dto.StockMovementRequest;
import com.example.shopflow.features.inventory.presentation.dto.TransferRequest;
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
@RequestMapping("/api/v1/inventory")
@Validated
public class InventoryController {

    private final InventoryService inventoryService;
    private final CurrentUserService currentUserService;

    public InventoryController(
            InventoryService inventoryService,
            CurrentUserService currentUserService
    ) {
        this.inventoryService = inventoryService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/balances")
    public ResponseEntity<ApiResponse<PageResponse<BalanceResponse>>> getBalances(
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long productId,
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Page index must not be negative")
            int page,
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "Page size must be at least 1")
            @Max(value = 100, message = "Page size must not exceed 100")
            int size,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<PageResponse<BalanceResponse>> response = new ApiResponse<>(
                true,
                "Inventory balances retrieved successfully",
                inventoryService.getBalances(warehouseId, productId, page, size),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/balances/{warehouseId}/{productId}")
    public ResponseEntity<ApiResponse<BalanceResponse>> getBalance(
            @PathVariable Long warehouseId,
            @PathVariable Long productId,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<BalanceResponse> response = new ApiResponse<>(
                true,
                "Inventory balance retrieved successfully",
                inventoryService.getBalance(warehouseId, productId),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/movements")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<MovementResponse>> recordMovement(
            @Valid @RequestBody StockMovementRequest request,
            @AuthenticationPrincipal Jwt jwt,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<MovementResponse> response = new ApiResponse<>(
                true,
                "Stock movement recorded successfully",
                inventoryService.recordMovement(
                        request,
                        currentUserService.require(jwt)
                ),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/transfers")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<List<MovementResponse>>> transfer(
            @Valid @RequestBody TransferRequest request,
            @AuthenticationPrincipal Jwt jwt,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<List<MovementResponse>> response = new ApiResponse<>(
                true,
                "Stock transferred successfully",
                inventoryService.transfer(request, currentUserService.require(jwt)),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/movements")
    public ResponseEntity<ApiResponse<PageResponse<MovementResponse>>> getMovements(
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) MovementType type,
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
        ApiResponse<PageResponse<MovementResponse>> response = new ApiResponse<>(
                true,
                "Inventory movements retrieved successfully",
                inventoryService.getMovements(
                        productId,
                        warehouseId,
                        type,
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

    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<List<LowStockResponse>>> getLowStock(
            @RequestParam Long warehouseId,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<List<LowStockResponse>> response = new ApiResponse<>(
                true,
                "Low stock products retrieved successfully",
                inventoryService.getLowStock(warehouseId),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }
}
