package com.pulsedesk.repository;

import com.pulsedesk.entity.Tenant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TenantRepository extends JpaRepository<Tenant, UUID> {

    Optional<Tenant> findByDomainIgnoreCase(String domain);

    Optional<Tenant> findByNameIgnoreCase(String name);
}
