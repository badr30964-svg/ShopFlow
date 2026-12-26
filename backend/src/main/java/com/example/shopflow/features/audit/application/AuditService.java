package com.example.shopflow.features.audit.application;

import com.example.shopflow.features.audit.domain.AuditLog;
import com.example.shopflow.features.audit.infrastructure.AuditLogRepository;
import com.example.shopflow.features.audit.presentation.dto.AuditLogResponse;
import com.example.shopflow.shared.response.PageResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void record(
            Long userId,
            String action,
            String entityType,
            Long entityId,
            String details
    ) {
        auditLogRepository.save(new AuditLog(
                userId,
                action,
                entityType,
                entityId,
                details
        ));
    }

    @Transactional(readOnly = true)
    public PageResponse<AuditLogResponse> getLogs(
            String action,
            String entityType,
            Long userId,
            Instant from,
            Instant to,
            int page,
            int size
    ) {
        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        return PageResponse.from(
                auditLogRepository.search(
                        action,
                        entityType,
                        userId,
                        from == null ? Instant.EPOCH : from,
                        to == null ? Instant.parse("9999-12-31T23:59:59Z") : to,
                        pageRequest
                ).map(AuditLogResponse::from)
        );
    }
}
