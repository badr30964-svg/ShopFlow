package com.example.shopflow.features.reporting.presentation;

import com.example.shopflow.features.reporting.application.ReportingService;
import com.example.shopflow.features.reporting.presentation.dto.DashboardResponse;
import com.example.shopflow.features.reporting.presentation.dto.GrossProfitResponse;
import com.example.shopflow.features.reporting.presentation.dto.InventoryReportResponse;
import com.example.shopflow.features.reporting.presentation.dto.PurchasesSummaryResponse;
import com.example.shopflow.features.reporting.presentation.dto.ReturnsSummaryResponse;
import com.example.shopflow.features.reporting.presentation.dto.SalesByDayResponse;
import com.example.shopflow.features.reporting.presentation.dto.SalesSummaryResponse;
import com.example.shopflow.shared.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
@PreAuthorize("hasRole('MANAGER')")
public class ReportController {

    private final ReportingService reportingService;

    public ReportController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }

    @GetMapping("/sales-summary")
    public ResponseEntity<ApiResponse<SalesSummaryResponse>> salesSummary(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant to,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<SalesSummaryResponse> response = new ApiResponse<>(
                true,
                "Sales summary retrieved successfully",
                reportingService.getSalesSummary(defaultFrom(from), defaultTo(to)),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/sales-by-day")
    public ResponseEntity<ApiResponse<List<SalesByDayResponse>>> salesByDay(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant to,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<List<SalesByDayResponse>> response = new ApiResponse<>(
                true,
                "Daily sales retrieved successfully",
                reportingService.getSalesByDay(defaultFrom(from), defaultTo(to)),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/inventory")
    public ResponseEntity<ApiResponse<InventoryReportResponse>> inventory(
            HttpServletRequest httpRequest
    ) {
        ApiResponse<InventoryReportResponse> response = new ApiResponse<>(
                true,
                "Inventory report retrieved successfully",
                reportingService.getInventoryReport(),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/purchases-summary")
    public ResponseEntity<ApiResponse<PurchasesSummaryResponse>> purchasesSummary(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant to,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<PurchasesSummaryResponse> response = new ApiResponse<>(
                true,
                "Purchases summary retrieved successfully",
                reportingService.getPurchasesSummary(defaultFrom(from), defaultTo(to)),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/gross-profit")
    public ResponseEntity<ApiResponse<GrossProfitResponse>> grossProfit(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant to,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<GrossProfitResponse> response = new ApiResponse<>(
                true,
                "Gross profit retrieved successfully",
                reportingService.getGrossProfit(defaultFrom(from), defaultTo(to)),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/returns-summary")
    public ResponseEntity<ApiResponse<ReturnsSummaryResponse>> returnsSummary(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant to,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<ReturnsSummaryResponse> response = new ApiResponse<>(
                true,
                "Returns summary retrieved successfully",
                reportingService.getReturnsSummary(defaultFrom(from), defaultTo(to)),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardResponse>> dashboard(
            HttpServletRequest httpRequest
    ) {
        ApiResponse<DashboardResponse> response = new ApiResponse<>(
                true,
                "Dashboard retrieved successfully",
                reportingService.getDashboard(),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    private Instant defaultFrom(Instant from) {
        return from == null ? Instant.EPOCH : from;
    }

    private Instant defaultTo(Instant to) {
        return to == null ? Instant.parse("9999-12-31T23:59:59Z") : to;
    }
}
