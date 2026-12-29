package com.harborline.carelink.audit;

import java.time.Instant;
import java.util.UUID;

public record AuditEventDto(
        UUID id,
        String actor,
        String action,
        String resourceType,
        String resourceId,
        String outcome,
        String correlationId,
        Instant occurredAt) {

    public static AuditEventDto from(AuditEvent event) {
        return new AuditEventDto(
                event.getId(),
                event.getActorSub(),
                event.getAction(),
                event.getResourceType(),
                event.getResourceId(),
                event.getOutcome(),
                event.getCorrelationId(),
                event.getOccurredAt());
    }
}
