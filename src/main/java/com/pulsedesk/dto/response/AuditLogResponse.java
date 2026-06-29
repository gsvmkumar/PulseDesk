package com.pulsedesk.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuditLogResponse {

    private UUID id;
    private UUID tenantId;
    private UUID ticketId;
    private UUID actorId;
    private String action;
    private String oldValue;
    private String newValue;
    private LocalDateTime timestamp;
}
