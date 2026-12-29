package com.harborline.carelink.audit;

import com.harborline.carelink.common.CorrelationIdFilter;
import com.harborline.carelink.security.CurrentUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

@Service
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    private final AuditEventRepository auditEventRepository;
    private final AppUserRepository appUserRepository;
    private final CurrentUser currentUser;
    private final Clock clock;

    public AuditService(
            AuditEventRepository auditEventRepository,
            AppUserRepository appUserRepository,
            CurrentUser currentUser,
            Clock clock) {
        this.auditEventRepository = auditEventRepository;
        this.appUserRepository = appUserRepository;
        this.currentUser = currentUser;
        this.clock = clock;
    }

    @Transactional
    public void record(String action, String resourceType, String resourceId, String outcome) {
        AppUser actor = resolveActor();
        AuditEvent event = new AuditEvent();
        event.setId(UUID.randomUUID());
        event.setActorId(actor == null ? null : actor.getId());
        event.setActorSub(currentUser.subject());
        event.setAction(action);
        event.setResourceType(resourceType);
        event.setResourceId(resourceId);
        event.setOutcome(outcome);
        event.setCorrelationId(MDC.get(CorrelationIdFilter.MDC_KEY));
        event.setOccurredAt(clock.instant());
        auditEventRepository.save(event);
        log.info("audit action={} resourceType={} resourceId={} outcome={}", action, resourceType, resourceId, outcome);
    }

    private AppUser resolveActor() {
        String subject = currentUser.subject();
        if (subject == null) {
            return null;
        }
        return appUserRepository.findByKeycloakSub(subject).orElseGet(() -> {
            AppUser user = new AppUser();
            user.setId(UUID.randomUUID());
            user.setKeycloakSub(subject);
            user.setDisplayName(currentUser.displayName());
            user.setCreatedAt(clock.instant());
            return appUserRepository.save(user);
        });
    }
}
