package com.pulsedesk.repository;

import com.pulsedesk.entity.AuditLog;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {

    Page<AuditLog> findByTenantId(UUID tenantId, Pageable pageable);

    Page<AuditLog> findByTenantIdAndTicketId(UUID tenantId, UUID ticketId, Pageable pageable);

    Page<AuditLog> findByTenantIdAndTimestampBetween(UUID tenantId, LocalDateTime from, LocalDateTime to, Pageable pageable);

    Page<AuditLog> findByTenantIdAndTicketIdAndTimestampBetween(
            UUID tenantId,
            UUID ticketId,
            LocalDateTime from,
            LocalDateTime to,
            Pageable pageable
    );
}
