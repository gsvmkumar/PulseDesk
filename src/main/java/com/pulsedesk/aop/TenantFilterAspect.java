package com.pulsedesk.aop;

import com.pulsedesk.tenant.TenantContext;
import jakarta.persistence.EntityManager;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.hibernate.Filter;
import org.hibernate.Session;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class TenantFilterAspect {

    private final EntityManager entityManager;

    @Around("within(com.pulsedesk.service..*)")
    public Object applyTenantFilter(ProceedingJoinPoint joinPoint) throws Throwable {
        UUID tenantId = TenantContext.getTenantId();
        Session session = entityManager.unwrap(Session.class);
        Filter filter = null;
        if (tenantId != null) {
            filter = session.enableFilter("tenantFilter");
            filter.setParameter("tenantId", tenantId);
        }
        try {
            return joinPoint.proceed();
        } finally {
            if (filter != null) {
                session.disableFilter("tenantFilter");
            }
        }
    }
}
