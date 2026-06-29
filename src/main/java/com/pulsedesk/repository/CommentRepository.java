package com.pulsedesk.repository;

import com.pulsedesk.entity.Comment;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, UUID> {

    List<Comment> findByTenantIdAndTicket_IdOrderByCreatedAtAsc(UUID tenantId, UUID ticketId);

    List<Comment> findByTenantIdAndTicket_IdAndIsInternalFalseOrderByCreatedAtAsc(UUID tenantId, UUID ticketId);
}
