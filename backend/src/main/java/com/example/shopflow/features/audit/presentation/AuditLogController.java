package com.example.shopflow.features.audit.presentation;

import com.example.shopflow.features.audit.application.AuditService;
import com.example.shopflow.features.audit.presentation.dto.AuditLogResponse;
import com.example.shopflow.shared.response.ApiResponse;
import com.example.shopflow.shared.response.PageResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/audit-logs")
@Validated
@PreAuthorize("hasRole('MANAGER')")
public class AuditLogController {

    private final AuditService auditService;

    public AuditLogController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<AuditLogResponse>>> getLogs(
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) Long userId,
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
        ApiResponse<PageResponse<AuditLogResponse>> response = new ApiResponse<>(
                true,
                "Audit logs retrieved successfully",
                auditService.getLogs(action, entityType, userId, from, to, page, size),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }
}
