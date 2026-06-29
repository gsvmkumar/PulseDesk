package com.pulsedesk.service;

import com.pulsedesk.dto.response.TenantResponse;
import com.pulsedesk.entity.Tenant;
import com.pulsedesk.exception.ResourceNotFoundException;
import com.pulsedesk.repository.TenantRepository;
import com.pulsedesk.security.SecurityUtils;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TenantService {

    private final TenantRepository tenantRepository;

    public TenantResponse getTenant(UUID id) {
        if (!SecurityUtils.currentTenantId().equals(id)) {
            throw new ResourceNotFoundException("Tenant not found");
        }
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));
        return TenantResponse.builder()
                .id(tenant.getId())
                .name(tenant.getName())
                .domain(tenant.getDomain())
                .active(tenant.isActive())
                .createdAt(tenant.getCreatedAt())
                .build();
    }
}
