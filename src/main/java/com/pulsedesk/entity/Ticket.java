package com.pulsedesk.entity;

import com.pulsedesk.enums.Category;
import com.pulsedesk.enums.Priority;
import com.pulsedesk.enums.TicketStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "tickets",
        indexes = {
                @Index(name = "idx_ticket_tenant_status", columnList = "tenant_id, status"),
                @Index(name = "idx_ticket_tenant_customer", columnList = "tenant_id, customer_id"),
                @Index(name = "idx_ticket_tenant_assignee", columnList = "tenant_id, assigned_agent_id"),
                @Index(name = "idx_ticket_tenant_sla", columnList = "tenant_id, sla_breached, sla_deadline")
        }
)
public class Ticket extends TenantScopedEntity {

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 5000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    @ManyToOne(optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @ManyToOne
    @JoinColumn(name = "assigned_agent_id")
    private User assignedAgent;

    @Column(nullable = false)
    private LocalDateTime slaDeadline;

    private LocalDateTime firstResponseAt;

    private LocalDateTime resolvedAt;

    private LocalDateTime closedAt;

    @Column(length = 2000)
    private String resolutionNotes;

    @Column(nullable = false)
    private boolean slaBreached = false;
}
