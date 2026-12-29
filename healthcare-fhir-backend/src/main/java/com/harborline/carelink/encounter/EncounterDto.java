package com.harborline.carelink.encounter;

import com.harborline.carelink.common.CodingDto;
import jakarta.validation.constraints.NotBlank;

public record EncounterDto(
        String id,
        String versionId,
        @NotBlank String patientId,
        @NotBlank String status,
        @NotBlank String classCode,
        CodingDto type,
        String periodStart,
        String periodEnd,
        String practitionerId,
        String organizationId,
        String reason) {
}
