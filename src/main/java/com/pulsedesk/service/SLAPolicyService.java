package com.pulsedesk.service;

import com.pulsedesk.dto.request.CreateSLAPolicyRequest;
import com.pulsedesk.dto.request.UpdateSLAPolicyRequest;
import com.pulsedesk.dto.response.SLAPolicyResponse;
import com.pulsedesk.entity.SLAPolicy;
import com.pulsedesk.exception.BadRequestException;
import com.pulsedesk.exception.ResourceNotFoundException;
import com.pulsedesk.repository.SLAPolicyRepository;
import com.pulsedesk.security.SecurityUtils;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SLAPolicyService {

    private final SLAPolicyRepository slaPolicyRepository;

    public Page<SLAPolicyResponse> getPolicies(Pageable pageable) {
        return slaPolicyRepository.findByTenantId(SecurityUtils.currentTenantId(), pageable).map(this::toResponse);
    }

    @Transactional
    public SLAPolicyResponse createPolicy(CreateSLAPolicyRequest request) {
        if (slaPolicyRepository.findByTenantIdAndPriority(SecurityUtils.currentTenantId(), request.getPriority()).isPresent()) {
            throw new BadRequestException("SLA policy already exists for this priority");
        }
        SLAPolicy policy = new SLAPolicy();
        policy.setTenantId(SecurityUtils.currentTenantId());
        policy.setPriority(request.getPriority());
        policy.setFirstResponseHours(request.getFirstResponseHours());
        policy.setResolutionHours(request.getResolutionHours());
        return toResponse(slaPolicyRepository.save(policy));
    }

    @Transactional
    public SLAPolicyResponse updatePolicy(UUID id, UpdateSLAPolicyRequest request) {
        SLAPolicy policy = slaPolicyRepository.findByIdAndTenantId(id, SecurityUtils.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("SLA policy not found"));
        policy.setFirstResponseHours(request.getFirstResponseHours());
        policy.setResolutionHours(request.getResolutionHours());
        return toResponse(slaPolicyRepository.save(policy));
    }

    public SLAPolicy getPolicyByPriority(UUID tenantId, com.pulsedesk.enums.Priority priority) {
        return slaPolicyRepository.findByTenantIdAndPriority(tenantId, priority)
                .orElseThrow(() -> new ResourceNotFoundException("SLA policy not found for priority " + priority));
    }

    private SLAPolicyResponse toResponse(SLAPolicy policy) {
        return SLAPolicyResponse.builder()
                .id(policy.getId())
                .tenantId(policy.getTenantId())
                .priority(policy.getPriority())
                .firstResponseHours(policy.getFirstResponseHours())
                .resolutionHours(policy.getResolutionHours())
                .createdAt(policy.getCreatedAt())
                .build();
    }
}
