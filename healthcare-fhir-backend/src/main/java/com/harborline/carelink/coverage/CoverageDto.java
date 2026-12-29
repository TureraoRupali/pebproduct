package com.harborline.carelink.coverage;

import jakarta.validation.constraints.NotBlank;

public record CoverageDto(
        String id,
        String versionId,
        @NotBlank String patientId,
        @NotBlank String status,
        @NotBlank String payerName,
        String organizationId,
        @NotBlank String memberId,
        String planName,
        String periodStart,
        String periodEnd) {
}
