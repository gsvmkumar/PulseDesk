package com.pulsedesk.service;

import com.pulsedesk.dto.response.AuditLogResponse;
import com.pulsedesk.entity.AuditLog;
import com.pulsedesk.repository.AuditLogRepository;
import com.pulsedesk.security.SecurityUtils;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public Page<AuditLogResponse> getLogs(UUID ticketId, LocalDateTime from, LocalDateTime to, Pageable pageable) {
        UUID tenantId = SecurityUtils.currentTenantId();
        Page<AuditLog> logs;
        if (ticketId != null && from != null && to != null) {
            logs = auditLogRepository.findByTenantIdAndTicketIdAndTimestampBetween(tenantId, ticketId, from, to, pageable);
        } else if (ticketId != null) {
            logs = auditLogRepository.findByTenantIdAndTicketId(tenantId, ticketId, pageable);
        } else if (from != null && to != null) {
            logs = auditLogRepository.findByTenantIdAndTimestampBetween(tenantId, from, to, pageable);
        } else {
            logs = auditLogRepository.findByTenantId(tenantId, pageable);
        }
        return logs.map(this::toResponse);
    }

    private AuditLogResponse toResponse(AuditLog log) {
        return AuditLogResponse.builder()
                .id(log.getId())
                .tenantId(log.getTenantId())
                .ticketId(log.getTicketId())
                .actorId(log.getActorId())
                .action(log.getAction())
                .oldValue(log.getOldValue())
                .newValue(log.getNewValue())
                .timestamp(log.getTimestamp())
                .build();
    }
}
