package com.pulsedesk.repository;

import com.pulsedesk.entity.Ticket;
import com.pulsedesk.enums.TicketStatus;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TicketRepository extends JpaRepository<Ticket, UUID> {

    Optional<Ticket> findByIdAndTenantId(UUID id, UUID tenantId);

    Page<Ticket> findByTenantId(UUID tenantId, Pageable pageable);

    Page<Ticket> findByTenantIdAndCustomer_Id(UUID tenantId, UUID customerId, Pageable pageable);

    @Query("""
            select t from Ticket t
            where t.tenantId = :tenantId
              and (t.assignedAgent.id = :agentId or t.assignedAgent is null)
            """)
    Page<Ticket> findAgentVisibleTickets(UUID tenantId, UUID agentId, Pageable pageable);

    List<Ticket> findByTenantIdAndStatusNotInAndSlaDeadlineBeforeAndSlaBreachedFalse(
            UUID tenantId,
            Collection<TicketStatus> statuses,
            LocalDateTime deadline
    );
}
