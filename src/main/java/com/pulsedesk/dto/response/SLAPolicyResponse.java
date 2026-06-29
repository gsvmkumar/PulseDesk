package com.pulsedesk.dto.response;

import com.pulsedesk.enums.Priority;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SLAPolicyResponse {

    private UUID id;
    private UUID tenantId;
    private Priority priority;
    private int firstResponseHours;
    private int resolutionHours;
    private LocalDateTime createdAt;
}
