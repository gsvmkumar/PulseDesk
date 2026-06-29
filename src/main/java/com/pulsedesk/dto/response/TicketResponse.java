package com.pulsedesk.dto.response;

import com.pulsedesk.enums.Category;
import com.pulsedesk.enums.Priority;
import com.pulsedesk.enums.TicketStatus;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TicketResponse {

    private UUID id;
    private UUID tenantId;
    private String title;
    private String description;
    private TicketStatus status;
    private Priority priority;
    private Category category;
    private UUID customerId;
    private String customerEmail;
    private UUID assignedAgentId;
    private String assignedAgentEmail;
    private LocalDateTime slaDeadline;
    private LocalDateTime firstResponseAt;
    private LocalDateTime resolvedAt;
    private LocalDateTime closedAt;
    private String resolutionNotes;
    private boolean slaBreached;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
