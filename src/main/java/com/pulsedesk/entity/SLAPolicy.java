package com.pulsedesk.entity;

import com.pulsedesk.enums.Priority;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
        name = "sla_policies",
        uniqueConstraints = @UniqueConstraint(name = "uk_sla_tenant_priority", columnNames = {"tenant_id", "priority"}),
        indexes = @Index(name = "idx_sla_tenant_priority", columnList = "tenant_id, priority")
)
public class SLAPolicy extends TenantScopedEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;

    @Column(nullable = false)
    private int firstResponseHours;

    @Column(nullable = false)
    private int resolutionHours;
}
