package com.pulsedesk.controller;

import com.pulsedesk.dto.request.AssignTicketRequest;
import com.pulsedesk.dto.request.CreateTicketRequest;
import com.pulsedesk.dto.request.ResolveTicketRequest;
import com.pulsedesk.dto.request.UpdateTicketStatusRequest;
import com.pulsedesk.dto.response.TicketResponse;
import com.pulsedesk.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@Tag(name = "Tickets")
public class TicketController {

    private final TicketService ticketService;

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create ticket")
    public TicketResponse createTicket(@Valid @RequestBody CreateTicketRequest request) {
        return ticketService.createTicket(request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','CUSTOMER')")
    @Operation(summary = "List tickets visible to current user")
    public Page<TicketResponse> getTickets(@PageableDefault(size = 20) Pageable pageable) {
        return ticketService.getTickets(pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','CUSTOMER')")
    @Operation(summary = "Get ticket details")
    public TicketResponse getTicket(@PathVariable UUID id) {
        return ticketService.getTicket(id);
    }

    @PutMapping("/{id}/assign")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Assign ticket to an agent")
    public TicketResponse assignTicket(@PathVariable UUID id, @Valid @RequestBody AssignTicketRequest request) {
        return ticketService.assignTicket(id, request);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    @Operation(summary = "Update ticket status")
    public TicketResponse updateStatus(@PathVariable UUID id, @Valid @RequestBody UpdateTicketStatusRequest request) {
        return ticketService.updateStatus(id, request);
    }

    @PutMapping("/{id}/resolve")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    @Operation(summary = "Resolve ticket")
    public TicketResponse resolveTicket(@PathVariable UUID id, @Valid @RequestBody ResolveTicketRequest request) {
        return ticketService.resolveTicket(id, request);
    }

    @PutMapping("/{id}/close")
    @PreAuthorize("hasAnyRole('ADMIN','CUSTOMER')")
    @Operation(summary = "Close ticket")
    public TicketResponse closeTicket(@PathVariable UUID id) {
        return ticketService.closeTicket(id);
    }

    @PutMapping("/{id}/reopen")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Reopen ticket")
    public TicketResponse reopenTicket(@PathVariable UUID id) {
        return ticketService.reopenTicket(id);
    }
}
