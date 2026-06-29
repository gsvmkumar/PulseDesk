package com.pulsedesk.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
        name = "audit_logs",
        indexes = {
                @Index(name = "idx_audit_tenant_ticket", columnList = "tenant_id, ticket_id"),
                @Index(name = "idx_audit_tenant_time", columnList = "tenant_id, timestamp")
        }
)
public class AuditLog extends TenantScopedEntity {

    private UUID ticketId;

    private UUID actorId;

    @Column(nullable = false)
    private String action;

    @Column(length = 10000)
    private String oldValue;

    @Column(length = 10000)
    private String newValue;

    @Column(nullable = false)
    private LocalDateTime timestamp;
}
