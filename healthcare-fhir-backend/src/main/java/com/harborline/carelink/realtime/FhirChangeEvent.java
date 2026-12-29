package com.harborline.carelink.realtime;

import java.time.Instant;

public record FhirChangeEvent(
        String action,
        String resourceType,
        String id,
        Instant occurredAt) {
}
