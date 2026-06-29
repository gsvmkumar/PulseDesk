package com.pulsedesk.scheduler;

import com.pulsedesk.entity.AuditLog;
import com.pulsedesk.entity.Tenant;
import com.pulsedesk.entity.Ticket;
import com.pulsedesk.entity.User;
import com.pulsedesk.enums.Role;
import com.pulsedesk.enums.TicketStatus;
import com.pulsedesk.repository.AuditLogRepository;
import com.pulsedesk.repository.TenantRepository;
import com.pulsedesk.repository.TicketRepository;
import com.pulsedesk.repository.UserRepository;
import com.pulsedesk.service.NotificationService;
import com.pulsedesk.service.TicketService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class SLAScheduler {

    private final TenantRepository tenantRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final TicketService ticketService;
    private final AuditLogRepository auditLogRepository;
    private final NotificationService notificationService;

    @Transactional
    @Scheduled(cron = "${pulsedesk.scheduler.sla-cron:0 */5 * * * *}")
    public void checkBreaches() {
        for (Tenant tenant : tenantRepository.findAll()) {
            if (!tenant.isActive()) {
                continue;
            }
            List<Ticket> tickets = ticketRepository.findByTenantIdAndStatusNotInAndSlaDeadlineBeforeAndSlaBreachedFalse(
                    tenant.getId(),
                    List.of(TicketStatus.RESOLVED, TicketStatus.CLOSED),
                    LocalDateTime.now()
            );
            List<User> admins = userRepository.findByTenantIdAndRoleAndActiveTrue(tenant.getId(), Role.ADMIN);
            User adminAssignee = admins.isEmpty() ? null : admins.get(0);
            for (Ticket ticket : tickets) {
                Ticket saved = ticketService.escalateForSla(ticket, adminAssignee);
                AuditLog logEntry = new AuditLog();
                logEntry.setTenantId(saved.getTenantId());
                logEntry.setTicketId(saved.getId());
                logEntry.setActorId(null);
                logEntry.setAction("TICKET_ESCALATED");
                logEntry.setOldValue("SLA breached");
                logEntry.setNewValue("Status changed to ESCALATED");
                logEntry.setTimestamp(LocalDateTime.now());
                auditLogRepository.save(logEntry);

                List<User> recipients = new ArrayList<>(admins);
                if (saved.getAssignedAgent() != null) {
                    recipients.add(saved.getAssignedAgent());
                }
                notificationService.sendTicketEscalated(saved, recipients.stream().distinct().toList());
                log.info("SLA escalated for ticket {} in tenant {}", saved.getId(), saved.getTenantId());
            }
        }
    }
}
