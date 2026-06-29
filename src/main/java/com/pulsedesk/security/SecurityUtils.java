package com.pulsedesk.security;

import com.pulsedesk.exception.BadRequestException;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static UserPrincipal currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            throw new BadRequestException("Authenticated user not found");
        }
        return principal;
    }

    public static UUID currentTenantId() {
        return currentUser().getTenantId();
    }
}
