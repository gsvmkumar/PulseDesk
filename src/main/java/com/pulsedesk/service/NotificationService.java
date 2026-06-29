package com.pulsedesk.service;

import com.pulsedesk.entity.Ticket;
import com.pulsedesk.entity.User;
import jakarta.mail.internet.MimeMessage;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Async("notificationExecutor")
    public void sendTicketCreated(Ticket ticket, List<User> recipients) {
        sendBulk("Ticket Created", "ticket-created", ticket, recipients, Map.of("ticket", ticket));
    }

    @Async("notificationExecutor")
    public void sendTicketAssigned(Ticket ticket, User agent) {
        sendBulk("Ticket Assigned", "ticket-assigned", ticket, List.of(agent), Map.of("ticket", ticket));
    }

    @Async("notificationExecutor")
    public void sendTicketEscalated(Ticket ticket, List<User> recipients) {
        sendBulk("Ticket Escalated", "ticket-escalated", ticket, recipients, Map.of("ticket", ticket));
    }

    @Async("notificationExecutor")
    public void sendTicketResolved(Ticket ticket, User customer) {
        sendBulk("Ticket Resolved", "ticket-resolved", ticket, List.of(customer), Map.of("ticket", ticket));
    }

    @Async("notificationExecutor")
    public void sendTicketClosed(Ticket ticket, User customer) {
        sendBulk("Ticket Closed", "ticket-closed", ticket, List.of(customer), Map.of("ticket", ticket));
    }

    private void sendBulk(String subject, String template, Ticket ticket, List<User> recipients, Map<String, Object> variables) {
        for (User recipient : recipients) {
            try {
                Context context = new Context();
                variables.forEach(context::setVariable);
                context.setVariable("recipient", recipient);
                String html = templateEngine.process("mail/" + template, context);

                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true);
                helper.setTo(recipient.getEmail());
                helper.setSubject(subject + " - " + ticket.getTitle());
                helper.setText(html, true);
                mailSender.send(message);
            } catch (Exception ex) {
                log.info("Mail fallback for {} <{}>: {}", recipient.getName(), recipient.getEmail(), subject);
            }
        }
    }
}
