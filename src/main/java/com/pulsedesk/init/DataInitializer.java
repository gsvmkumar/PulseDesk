package com.pulsedesk.init;

import com.pulsedesk.entity.SLAPolicy;
import com.pulsedesk.entity.Tenant;
import com.pulsedesk.entity.Ticket;
import com.pulsedesk.entity.User;
import com.pulsedesk.enums.Category;
import com.pulsedesk.enums.Priority;
import com.pulsedesk.enums.Role;
import com.pulsedesk.enums.TicketStatus;
import com.pulsedesk.repository.SLAPolicyRepository;
import com.pulsedesk.repository.TenantRepository;
import com.pulsedesk.repository.TicketRepository;
import com.pulsedesk.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final SLAPolicyRepository slaPolicyRepository;
    private final TicketRepository ticketRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (tenantRepository.findByDomainIgnoreCase("acme.com").isPresent()) {
            return;
        }

        Tenant tenant = new Tenant();
        tenant.setName("Acme Corp");
        tenant.setDomain("acme.com");
        tenant.setActive(true);
        tenant = tenantRepository.save(tenant);

        User admin = createUser(tenant, "Admin", "admin@acme.com", "Admin@123", Role.ADMIN);
        User agent1 = createUser(tenant, "Agent One", "agent1@acme.com", "Agent@123", Role.AGENT);
        User agent2 = createUser(tenant, "Agent Two", "agent2@acme.com", "Agent@123", Role.AGENT);
        User customer1 = createUser(tenant, "Customer One", "customer1@acme.com", "Customer@123", Role.CUSTOMER);
        User customer2 = createUser(tenant, "Customer Two", "customer2@acme.com", "Customer@123", Role.CUSTOMER);

        seedPolicies(tenant);
        seedTickets(tenant, admin, agent1, agent2, customer1, customer2);
    }

    private User createUser(Tenant tenant, String name, String email, String password, Role role) {
        User user = new User();
        user.setTenantId(tenant.getId());
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(role);
        user.setActive(true);
        return userRepository.save(user);
    }

    private void seedPolicies(Tenant tenant) {
        List.of(
                buildPolicy(tenant, Priority.CRITICAL, 1, 4),
                buildPolicy(tenant, Priority.HIGH, 2, 8),
                buildPolicy(tenant, Priority.MEDIUM, 4, 24),
                buildPolicy(tenant, Priority.LOW, 8, 48)
        ).forEach(slaPolicyRepository::save);
    }

    private SLAPolicy buildPolicy(Tenant tenant, Priority priority, int firstResponse, int resolution) {
        SLAPolicy policy = new SLAPolicy();
        policy.setTenantId(tenant.getId());
        policy.setPriority(priority);
        policy.setFirstResponseHours(firstResponse);
        policy.setResolutionHours(resolution);
        return policy;
    }

    private void seedTickets(Tenant tenant, User admin, User agent1, User agent2, User customer1, User customer2) {
        ticketRepository.save(buildTicket(tenant, customer1, agent1, "Login issue", "Unable to sign in", Priority.HIGH,
                Category.ACCOUNT, TicketStatus.IN_PROGRESS, LocalDateTime.now().plusHours(8)));
        ticketRepository.save(buildTicket(tenant, customer2, agent2, "Billing mismatch", "Invoice looks incorrect", Priority.MEDIUM,
                Category.BILLING, TicketStatus.OPEN, LocalDateTime.now().plusHours(24)));
        Ticket resolved = buildTicket(tenant, customer1, admin, "Feature request", "Need export support", Priority.LOW,
                Category.GENERAL, TicketStatus.RESOLVED, LocalDateTime.now().plusHours(48));
        resolved.setResolvedAt(LocalDateTime.now().minusHours(2));
        resolved.setResolutionNotes("Shared workaround with customer.");
        ticketRepository.save(resolved);
    }

    private Ticket buildTicket(
            Tenant tenant,
            User customer,
            User assignedAgent,
            String title,
            String description,
            Priority priority,
            Category category,
            TicketStatus status,
            LocalDateTime slaDeadline) {
        Ticket ticket = new Ticket();
        ticket.setTenantId(tenant.getId());
        ticket.setCustomer(customer);
        ticket.setAssignedAgent(assignedAgent);
        ticket.setTitle(title);
        ticket.setDescription(description);
        ticket.setPriority(priority);
        ticket.setCategory(category);
        ticket.setStatus(status);
        ticket.setSlaDeadline(slaDeadline);
        ticket.setFirstResponseAt(LocalDateTime.now().minusHours(1));
        return ticket;
    }
}
