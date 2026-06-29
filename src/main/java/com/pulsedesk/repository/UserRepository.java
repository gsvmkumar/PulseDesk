package com.pulsedesk.repository;

import com.pulsedesk.entity.User;
import com.pulsedesk.enums.Role;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByTenantIdAndEmailIgnoreCase(UUID tenantId, String email);

    boolean existsByTenantIdAndEmailIgnoreCase(UUID tenantId, String email);

    Page<User> findByTenantId(UUID tenantId, Pageable pageable);

    List<User> findByTenantIdAndRoleAndActiveTrue(UUID tenantId, Role role);

    Optional<User> findByIdAndTenantId(UUID id, UUID tenantId);
}
