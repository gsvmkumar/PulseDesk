package com.pulsedesk.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TenantResponse {

    private UUID id;
    private String name;
    private String domain;
    private boolean active;
    private LocalDateTime createdAt;
}
