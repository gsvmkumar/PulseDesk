package com.pulsedesk.repository;

import com.pulsedesk.entity.SLAPolicy;
import com.pulsedesk.enums.Priority;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SLAPolicyRepository extends JpaRepository<SLAPolicy, UUID> {

    Optional<SLAPolicy> findByTenantIdAndPriority(UUID tenantId, Priority priority);

    Optional<SLAPolicy> findByIdAndTenantId(UUID id, UUID tenantId);

    Page<SLAPolicy> findByTenantId(UUID tenantId, Pageable pageable);
}
