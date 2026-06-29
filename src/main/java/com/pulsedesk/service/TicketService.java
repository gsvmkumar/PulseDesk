package com.pulsedesk.service;

import com.pulsedesk.aop.Auditable;
import com.pulsedesk.dto.request.AssignTicketRequest;
import com.pulsedesk.dto.request.CreateTicketRequest;
import com.pulsedesk.dto.request.ResolveTicketRequest;
import com.pulsedesk.dto.request.UpdateTicketStatusRequest;
import com.pulsedesk.dto.response.TicketResponse;
import com.pulsedesk.entity.SLAPolicy;
import com.pulsedesk.entity.Ticket;
import com.pulsedesk.entity.User;
import com.pulsedesk.enums.Role;
import com.pulsedesk.enums.TicketStatus;
import com.pulsedesk.exception.BadRequestException;
import com.pulsedesk.exception.InvalidStatusTransitionException;
import com.pulsedesk.exception.ResourceNotFoundException;
import com.pulsedesk.repository.TicketRepository;
import com.pulsedesk.repository.UserRepository;
import com.pulsedesk.security.SecurityUtils;
import com.pulsedesk.security.UserPrincipal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final SLAPolicyService slaPolicyService;
    private final AiCategorizationService aiCategorizationService;
    private final NotificationService notificationService;

    @Auditable(action = "TICKET_CREATED")
    @Transactional
    public TicketResponse createTicket(CreateTicketRequest request) {
        UserPrincipal principal = SecurityUtils.currentUser();
        User customer = userRepository.findByIdAndTenantId(principal.getUserId(), principal.getTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        SLAPolicy slaPolicy = slaPolicyService.getPolicyByPriority(principal.getTenantId(), request.getPriority());

        Ticket ticket = new Ticket();
        ticket.setTenantId(principal.getTenantId());
        ticket.setTitle(request.getTitle());
        ticket.setDescription(request.getDescription());
        ticket.setPriority(request.getPriority());
        ticket.setCategory(aiCategorizationService.categorize(request.getDescription()));
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setCustomer(customer);
        ticket.setSlaDeadline(LocalDateTime.now().plusHours(slaPolicy.getResolutionHours()));
        Ticket saved = ticketRepository.save(ticket);

        List<User> admins = userRepository.findByTenantIdAndRoleAndActiveTrue(principal.getTenantId(), Role.ADMIN);
        notificationService.sendTicketCreated(saved, admins);
        return toResponse(saved);
    }

    public Page<TicketResponse> getTickets(Pageable pageable) {
        UserPrincipal principal = SecurityUtils.currentUser();
        Page<Ticket> page = switch (principal.getRole()) {
            case ADMIN -> ticketRepository.findByTenantId(principal.getTenantId(), pageable);
            case AGENT -> ticketRepository.findAgentVisibleTickets(principal.getTenantId(), principal.getUserId(), pageable);
            case CUSTOMER -> ticketRepository.findByTenantIdAndCustomer_Id(principal.getTenantId(), principal.getUserId(), pageable);
        };
        return page.map(this::toResponse);
    }

    public TicketResponse getTicket(UUID id) {
        return toResponse(getAccessibleTicket(id));
    }

    @Auditable(action = "TICKET_ASSIGNED")
    @Transactional
    public TicketResponse assignTicket(UUID ticketId, AssignTicketRequest request) {
        Ticket ticket = getTicketEntity(ticketId);
        User agent = userRepository.findByIdAndTenantId(request.getAgentId(), ticket.getTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found"));
        if (agent.getRole() != Role.AGENT) {
            throw new BadRequestException("Assigned user must be an agent");
        }
        ticket.setAssignedAgent(agent);
        if (ticket.getStatus() == TicketStatus.OPEN) {
            ticket.setStatus(TicketStatus.ASSIGNED);
        }
        Ticket saved = ticketRepository.save(ticket);
        notificationService.sendTicketAssigned(saved, agent);
        return toResponse(saved);
    }

    @Auditable(action = "STATUS_CHANGED")
    @Transactional
    public TicketResponse updateStatus(UUID ticketId, UpdateTicketStatusRequest request) {
        Ticket ticket = getAccessibleTicket(ticketId);
        validateAgentUpdateAccess(ticket);
        TicketStatus target = request.getStatus();
        TicketStatus current = ticket.getStatus();

        boolean valid = (current == TicketStatus.OPEN && target == TicketStatus.IN_PROGRESS)
                || (current == TicketStatus.ASSIGNED && target == TicketStatus.IN_PROGRESS)
                || (current == TicketStatus.REOPENED && target == TicketStatus.IN_PROGRESS)
                || (Set.of(TicketStatus.OPEN, TicketStatus.ASSIGNED, TicketStatus.IN_PROGRESS, TicketStatus.REOPENED).contains(current)
                && target == TicketStatus.ESCALATED);
        if (!valid) {
            throw new InvalidStatusTransitionException("Invalid status transition: " + current + " -> " + target);
        }

        ticket.setStatus(target);
        if (ticket.getFirstResponseAt() == null) {
            ticket.setFirstResponseAt(LocalDateTime.now());
        }
        return toResponse(ticketRepository.save(ticket));
    }

    @Auditable(action = "TICKET_RESOLVED")
    @Transactional
    public TicketResponse resolveTicket(UUID ticketId, ResolveTicketRequest request) {
        Ticket ticket = getAccessibleTicket(ticketId);
        validateAgentUpdateAccess(ticket);
        if (ticket.getStatus() != TicketStatus.IN_PROGRESS) {
            throw new InvalidStatusTransitionException("Only IN_PROGRESS tickets can be resolved");
        }
        ticket.setStatus(TicketStatus.RESOLVED);
        ticket.setResolvedAt(LocalDateTime.now());
        ticket.setResolutionNotes(request.getResolutionNotes());
        Ticket saved = ticketRepository.save(ticket);
        notificationService.sendTicketResolved(saved, saved.getCustomer());
        return toResponse(saved);
    }

    @Transactional
    public TicketResponse closeTicket(UUID ticketId) {
        Ticket ticket = getAccessibleTicket(ticketId);
        if (ticket.getStatus() != TicketStatus.RESOLVED) {
            throw new InvalidStatusTransitionException("Only RESOLVED tickets can be closed");
        }
        UserPrincipal principal = SecurityUtils.currentUser();
        if (principal.getRole() == Role.CUSTOMER && !ticket.getCustomer().getId().equals(principal.getUserId())) {
            throw new AccessDeniedException("You cannot close this ticket");
        }
        ticket.setStatus(TicketStatus.CLOSED);
        ticket.setClosedAt(LocalDateTime.now());
        Ticket saved = ticketRepository.save(ticket);
        notificationService.sendTicketClosed(saved, saved.getCustomer());
        return toResponse(saved);
    }

    @Transactional
    public TicketResponse reopenTicket(UUID ticketId) {
        Ticket ticket = getAccessibleTicket(ticketId);
        UserPrincipal principal = SecurityUtils.currentUser();
        if (principal.getRole() != Role.CUSTOMER || !ticket.getCustomer().getId().equals(principal.getUserId())) {
            throw new AccessDeniedException("Only the ticket customer can reopen");
        }
        if (!(ticket.getStatus() == TicketStatus.RESOLVED || ticket.getStatus() == TicketStatus.CLOSED)) {
            throw new InvalidStatusTransitionException("Only RESOLVED or CLOSED tickets can be reopened");
        }
        ticket.setStatus(TicketStatus.REOPENED);
        ticket.setResolvedAt(null);
        ticket.setClosedAt(null);
        return toResponse(ticketRepository.save(ticket));
    }

    @Transactional
    public Ticket escalateForSla(Ticket ticket, User adminAssignee) {
        ticket.setSlaBreached(true);
        ticket.setStatus(TicketStatus.ESCALATED);
        if (adminAssignee != null) {
            ticket.setAssignedAgent(adminAssignee);
        }
        return ticketRepository.save(ticket);
    }

    public Ticket getTicketEntity(UUID ticketId) {
        return ticketRepository.findByIdAndTenantId(ticketId, SecurityUtils.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));
    }

    public Ticket getAccessibleTicket(UUID ticketId) {
        Ticket ticket = getTicketEntity(ticketId);
        UserPrincipal principal = SecurityUtils.currentUser();
        if (principal.getRole() == Role.CUSTOMER && !ticket.getCustomer().getId().equals(principal.getUserId())) {
            throw new AccessDeniedException("You cannot access this ticket");
        }
        if (principal.getRole() == Role.AGENT) {
            UUID assignedAgentId = ticket.getAssignedAgent() != null ? ticket.getAssignedAgent().getId() : null;
            if (assignedAgentId != null && !assignedAgentId.equals(principal.getUserId())) {
                throw new AccessDeniedException("You cannot access this ticket");
            }
        }
        return ticket;
    }

    private void validateAgentUpdateAccess(Ticket ticket) {
        UserPrincipal principal = SecurityUtils.currentUser();
        if (principal.getRole() == Role.AGENT) {
            UUID assignedAgentId = ticket.getAssignedAgent() != null ? ticket.getAssignedAgent().getId() : null;
            if (assignedAgentId != null && !assignedAgentId.equals(principal.getUserId())) {
                throw new AccessDeniedException("Ticket is assigned to another agent");
            }
        }
    }

    public TicketResponse toResponse(Ticket ticket) {
        return TicketResponse.builder()
                .id(ticket.getId())
                .tenantId(ticket.getTenantId())
                .title(ticket.getTitle())
                .description(ticket.getDescription())
                .status(ticket.getStatus())
                .priority(ticket.getPriority())
                .category(ticket.getCategory())
                .customerId(ticket.getCustomer().getId())
                .customerEmail(ticket.getCustomer().getEmail())
                .assignedAgentId(ticket.getAssignedAgent() != null ? ticket.getAssignedAgent().getId() : null)
                .assignedAgentEmail(ticket.getAssignedAgent() != null ? ticket.getAssignedAgent().getEmail() : null)
                .slaDeadline(ticket.getSlaDeadline())
                .firstResponseAt(ticket.getFirstResponseAt())
                .resolvedAt(ticket.getResolvedAt())
                .closedAt(ticket.getClosedAt())
                .resolutionNotes(ticket.getResolutionNotes())
                .slaBreached(ticket.isSlaBreached())
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .build();
    }
}
