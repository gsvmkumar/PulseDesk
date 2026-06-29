package com.pulsedesk.aop;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pulsedesk.entity.AuditLog;
import com.pulsedesk.repository.AuditLogRepository;
import com.pulsedesk.security.UserPrincipal;
import com.pulsedesk.tenant.TenantContext;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    @Around("@annotation(com.pulsedesk.aop.Auditable)")
    public Object audit(ProceedingJoinPoint joinPoint) throws Throwable {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        Auditable auditable = method.getAnnotation(Auditable.class);
        String before = safeJson(joinPoint.getArgs());
        Object result = joinPoint.proceed();
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId != null) {
            AuditLog log = new AuditLog();
            log.setTenantId(tenantId);
            log.setTicketId(extractTicketId(joinPoint.getArgs(), result));
            log.setActorId(extractActorId());
            log.setAction(auditable.action());
            log.setOldValue(before);
            log.setNewValue(safeJson(result));
            log.setTimestamp(LocalDateTime.now());
            auditLogRepository.save(log);
        }
        return result;
    }

    private UUID extractActorId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal principal) {
            return principal.getUserId();
        }
        return null;
    }

    private UUID extractTicketId(Object[] args, Object result) {
        for (Object value : Arrays.asList(result)) {
            UUID id = readUuidProperty(value, "id", "ticketId");
            if (id != null) {
                return id;
            }
        }
        for (Object arg : args) {
            UUID id = readUuidProperty(arg, "ticketId", "id");
            if (id != null) {
                return id;
            }
            if (arg instanceof UUID uuid) {
                return uuid;
            }
        }
        return null;
    }

    private UUID readUuidProperty(Object source, String... names) {
        if (source == null) {
            return null;
        }
        for (String name : names) {
            try {
                Method method = source.getClass().getMethod("get" + Character.toUpperCase(name.charAt(0)) + name.substring(1));
                Object value = method.invoke(source);
                if (value instanceof UUID uuid) {
                    return uuid;
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private String safeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            return String.valueOf(value);
        }
    }
}
