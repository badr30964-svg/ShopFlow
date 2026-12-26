package com.example.shopflow.features.returns.presentation;

import com.example.shopflow.features.returns.application.ReturnService;
import com.example.shopflow.features.returns.domain.ReturnStatus;
import com.example.shopflow.features.returns.presentation.dto.ApproveReturnRequest;
import com.example.shopflow.features.returns.presentation.dto.CreateSalesReturnRequest;
import com.example.shopflow.features.returns.presentation.dto.RejectReturnRequest;
import com.example.shopflow.features.returns.presentation.dto.SalesReturnResponse;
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

@RestController
@RequestMapping("/api/v1/returns")
@Validated
public class ReturnController {

    private final ReturnService returnService;
    private final CurrentUserService currentUserService;

    public ReturnController(
            ReturnService returnService,
            CurrentUserService currentUserService
    ) {
        this.returnService = returnService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<SalesReturnResponse>>> getReturns(
            @RequestParam(required = false) ReturnStatus status,
            @RequestParam(required = false) Long saleId,
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Page index must not be negative")
            int page,
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "Page size must be at least 1")
            @Max(value = 100, message = "Page size must not exceed 100")
            int size,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<PageResponse<SalesReturnResponse>> response = new ApiResponse<>(
                true,
                "Returns retrieved successfully",
                returnService.getSalesReturns(status, saleId, page, size),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SalesReturnResponse>> getReturn(
            @PathVariable Long id,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<SalesReturnResponse> response = new ApiResponse<>(
                true,
                "Return retrieved successfully",
                returnService.getSalesReturn(id),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/sales/{saleId}")
    public ResponseEntity<ApiResponse<SalesReturnResponse>> createReturn(
            @PathVariable Long saleId,
            @Valid @RequestBody CreateSalesReturnRequest request,
            @AuthenticationPrincipal Jwt jwt,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<SalesReturnResponse> response = new ApiResponse<>(
                true,
                "Return request created successfully",
                returnService.createSalesReturn(
                        saleId,
                        request,
                        currentUserService.require(jwt)
                ),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<SalesReturnResponse>> approve(
            @PathVariable Long id,
            @Valid @RequestBody ApproveReturnRequest request,
            @AuthenticationPrincipal Jwt jwt,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<SalesReturnResponse> response = new ApiResponse<>(
                true,
                "Return approved successfully",
                returnService.approveReturn(
                        id,
                        request,
                        currentUserService.require(jwt)
                ),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<SalesReturnResponse>> reject(
            @PathVariable Long id,
            @Valid @RequestBody RejectReturnRequest request,
            @AuthenticationPrincipal Jwt jwt,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<SalesReturnResponse> response = new ApiResponse<>(
                true,
                "Return rejected successfully",
                returnService.rejectReturn(
                        id,
                        request.notes(),
                        currentUserService.require(jwt)
                ),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<SalesReturnResponse>> complete(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<SalesReturnResponse> response = new ApiResponse<>(
                true,
                "Return completed successfully",
                returnService.completeReturn(id, currentUserService.require(jwt)),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }
}
