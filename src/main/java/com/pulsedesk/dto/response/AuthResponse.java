package com.pulsedesk.dto.response;

import com.pulsedesk.enums.Role;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthResponse {

    private String accessToken;
    private UUID userId;
    private UUID tenantId;
    private String email;
    private Role role;
}
