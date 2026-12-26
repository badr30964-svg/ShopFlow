package com.example.shopflow.features.audit.infrastructure;

import com.example.shopflow.features.audit.domain.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    @Query("""
            select log from AuditLog log
            where (:action is null or log.action = :action)
            and (:entityType is null or log.entityType = :entityType)
            and (:userId is null or log.userId = :userId)
            and log.createdAt >= :from
            and log.createdAt <= :to
            """)
    Page<AuditLog> search(
            @Param("action") String action,
            @Param("entityType") String entityType,
            @Param("userId") Long userId,
            @Param("from") Instant from,
            @Param("to") Instant to,
            Pageable pageable
    );
}
